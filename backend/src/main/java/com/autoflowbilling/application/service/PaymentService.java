package com.autoflowbilling.application.service;

import com.autoflowbilling.application.exception.ApplicationException;
import com.autoflowbilling.application.gateway.MercadoPagoGateway;
import com.autoflowbilling.domain.billing.AttemptStatus;
import com.autoflowbilling.domain.billing.PaymentStatus;
import com.autoflowbilling.domain.orcamento.StatusOrcamento;
import com.autoflowbilling.infrastructure.persistence.entity.billing.PaymentAttemptEntity;
import com.autoflowbilling.infrastructure.persistence.repository.BillingObligationRepository;
import com.autoflowbilling.infrastructure.persistence.repository.OrcamentoRepository;
import com.autoflowbilling.infrastructure.persistence.repository.PaymentAttemptRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

@Service
public class PaymentService {
    private final BillingObligationRepository obligationRepository;
    private final PaymentAttemptRepository attemptRepository;
    private final OrcamentoRepository orcamentoRepository;
    private final MercadoPagoGateway mercadoPago;
    private final ObjectMapper objectMapper;
    private final Clock clock;
    private final String notificationUrl;
    private final String defaultCardToken;

    public PaymentService(BillingObligationRepository obligationRepository,
                          PaymentAttemptRepository attemptRepository,
                          OrcamentoRepository orcamentoRepository,
                          MercadoPagoGateway mercadoPago,
                          ObjectMapper objectMapper,
                          Clock clock,
                          @Value("${app.mercadopago.notification-url:}") String notificationUrl,
                          @Value("${app.mercadopago.default-card-token:TOKEN-APPROVED}") String defaultCardToken) {
        this.obligationRepository = obligationRepository;
        this.attemptRepository = attemptRepository;
        this.orcamentoRepository = orcamentoRepository;
        this.mercadoPago = mercadoPago;
        this.objectMapper = objectMapper;
        this.clock = clock;
        this.notificationUrl = notificationUrl;
        this.defaultCardToken = defaultCardToken;
    }

    public record CardData(String token, String paymentMethodId, Integer installments) {
    }

    @Transactional
    public Map<String, Object> startAttempt(Long ordemServicoId, String attemptKey, CardData card) {
        var obligation = obligationRepository.findByOrdemServicoId(ordemServicoId)
                .orElseThrow(() -> ApplicationException.notFound("Obrigação financeira não criada"));
        if (obligation.getStatus() == PaymentStatus.CONFIRMED) {
            throw ApplicationException.conflict("Obrigação já confirmada");
        }
        var existing = attemptRepository.findByObligationIdAndAttemptKey(obligation.getId(), attemptKey);
        if (existing.isPresent()) {
            return Map.of("attemptId", existing.get().getId().toString(),
                    "status", existing.get().getStatus().name(),
                    "externalPaymentId", existing.get().getExternalPaymentId() == null ? "" : existing.get().getExternalPaymentId());
        }
        if (obligation.getStatus() == PaymentStatus.PENDENTE
                && attemptRepository.findByObligationId(obligation.getId()).stream().anyMatch(a ->
                a.getStatus() == AttemptStatus.DECLINED)) {
            // Nova tentativa só é criada após reconciliação explícita da recusa.
        } else if (attemptRepository.findByObligationId(obligation.getId()).stream().anyMatch(a ->
                a.getStatus() == AttemptStatus.PENDENTE || a.getStatus() == AttemptStatus.DESCONHECIDO)) {
            throw ApplicationException.conflict("Existe tentativa pendente ou desconhecida");
        }

        var attempt = attemptRepository.save(PaymentAttemptEntity.builder()
                .obligationId(obligation.getId()).attemptKey(attemptKey)
                .valor(obligation.getValor()).moeda(obligation.getMoeda())
                .status(AttemptStatus.PENDENTE).createdAt(LocalDateTime.now(clock)).build());
        var providerResponse = callProvider(attempt, obligation.getOrdemServicoId(), card);
        attempt.setProviderResponse(toJson(providerResponse));
        applyProviderResponse(attempt, obligation, providerResponse);
        attemptRepository.save(attempt);
        obligationRepository.save(obligation);
        return Map.of("attemptId", attempt.getId().toString(),
                "status", attempt.getStatus().name(),
                "externalPaymentId", attempt.getExternalPaymentId() == null ? "" : attempt.getExternalPaymentId());
    }

    @Transactional
    public Map<String, Object> reconcile(Long attemptId) {
        var attempt = attemptRepository.findById(attemptId)
                .orElseThrow(() -> ApplicationException.notFound("Tentativa não encontrada"));
        if (attempt.getStatus() == AttemptStatus.CONFIRMED || attempt.getStatus() == AttemptStatus.DECLINED) {
            return Map.of("attemptId", attemptId.toString(), "status", attempt.getStatus().name());
        }
        var obligation = obligationRepository.findById(attempt.getObligationId())
                .orElseThrow(() -> ApplicationException.notFound("Obrigação não encontrada"));
        Map<String, Object> response;
        var found = mercadoPago.findPayment(attempt.getAttemptKey());
        if (found.isEmpty()) {
            attempt.setStatus(AttemptStatus.DESCONHECIDO);
            attempt.setReconciledAt(LocalDateTime.now(clock));
            obligation.setStatus(PaymentStatus.DESCONHECIDO);
            attemptRepository.save(attempt);
            obligationRepository.save(obligation);
            return Map.of("attemptId", attemptId.toString(), "status", "DESCONHECIDO");
        }
        response = found.get();
        applyProviderResponse(attempt, obligation, response);
        attempt.setProviderResponse(toJson(response));
        attemptRepository.save(attempt);
        obligationRepository.save(obligation);
        return Map.of("attemptId", attemptId.toString(), "status", attempt.getStatus().name());
    }

    private Map<String, Object> callProvider(PaymentAttemptEntity attempt, Long ordemServicoId, CardData card) {
        try {
            return mercadoPago.createPayment(attempt.getAttemptKey(),
                    buildPaymentRequest(attempt, ordemServicoId, card));
        } catch (RuntimeException exception) {
            attempt.setStatus(AttemptStatus.DESCONHECIDO);
            attempt.setReconciledAt(LocalDateTime.now(clock));
            return Map.of("status", "UNKNOWN");
        }
    }

    private Map<String, Object> buildPaymentRequest(PaymentAttemptEntity attempt, Long ordemServicoId, CardData card) {
        var payer = orcamentoRepository.findAllByOrdemServicoId(ordemServicoId).stream()
                .filter(o -> o.getStatus() == StatusOrcamento.APROVADO)
                .findFirst().map(o -> o.getCliente()).orElse(null);
        var payerBody = new LinkedHashMap<String, Object>();
        if (payer != null) {
            String document = payer.getCpfCnpj() == null ? "" : payer.getCpfCnpj().replaceAll("\\D", "");
            payerBody.put("email", payer.getEmail());
            payerBody.put("identification", Map.of(
                    "type", document.length() > 11 ? "CNPJ" : "CPF",
                    "number", document));
        }
        var body = new LinkedHashMap<String, Object>();
        body.put("transaction_amount", attempt.getValor());
        body.put("token", card != null && card.token() != null ? card.token() : defaultCardToken);
        body.put("description", "Servico de manutencao OS " + ordemServicoId);
        body.put("installments", card != null && card.installments() != null ? card.installments() : 1);
        body.put("payment_method_id", card != null && card.paymentMethodId() != null ? card.paymentMethodId() : "master");
        body.put("external_reference", "OS-" + ordemServicoId);
        if (!notificationUrl.isBlank()) body.put("notification_url", notificationUrl);
        body.put("payer", payerBody);
        return body;
    }

    private String toJson(Map<String, Object> response) {
        try {
            return objectMapper.writeValueAsString(response);
        } catch (JsonProcessingException exception) {
            return String.valueOf(response);
        }
    }

    private void applyProviderResponse(PaymentAttemptEntity attempt,
                                       com.autoflowbilling.infrastructure.persistence.entity.billing.BillingObligationEntity obligation,
                                       Map<String, Object> response) {
        String status = String.valueOf(response.getOrDefault("status", "UNKNOWN")).toUpperCase();
        Object external = response.get("id");
        if (external != null) attempt.setExternalPaymentId(external.toString());
        attempt.setProviderStatus(status);
        if ("APPROVED".equals(status)) {
            attempt.setStatus(AttemptStatus.CONFIRMED);
            attempt.setReconciledAt(LocalDateTime.now(clock));
            obligation.setStatus(PaymentStatus.CONFIRMED);
            obligation.setConfirmadoEm(LocalDateTime.now(clock));
        } else if ("REJECTED".equals(status) || "CANCELLED".equals(status)) {
            attempt.setStatus(AttemptStatus.DECLINED);
            attempt.setReconciledAt(LocalDateTime.now(clock));
            obligation.setStatus(PaymentStatus.PENDENTE);
        } else if ("PENDING".equals(status) || "IN_PROCESS".equals(status)) {
            attempt.setStatus(AttemptStatus.PENDENTE);
            obligation.setStatus(PaymentStatus.PENDENTE);
        } else {
            attempt.setStatus(AttemptStatus.DESCONHECIDO);
            obligation.setStatus(PaymentStatus.DESCONHECIDO);
        }
    }
}
