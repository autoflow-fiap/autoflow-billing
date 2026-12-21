package com.autoflowbilling.infrastructure.payment;

import com.autoflowbilling.application.gateway.MercadoPagoGateway;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Simula o POST /v1/payments do Mercado Pago dentro do próprio Billing, sem chamada de rede.
 * O cenário é escolhido pelo token do cartão: TOKEN-REJECTED recusa, TOKEN-PENDING deixa em
 * análise e TOKEN-UNKNOWN simula timeout (o pagamento existe e só aparece na reconciliação).
 */
@Component
public class SimulatedMercadoPagoGateway implements MercadoPagoGateway {
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSSXXX");

    private final Clock clock;
    private final Map<String, Map<String, Object>> payments = new ConcurrentHashMap<>();

    public SimulatedMercadoPagoGateway(Clock clock) {
        this.clock = clock;
    }

    @Override
    public Map<String, Object> createPayment(String idempotencyKey, Map<String, Object> request) {
        if (idempotencyKey == null || idempotencyKey.isBlank()) {
            throw new IllegalArgumentException("X-Idempotency-Key é obrigatório");
        }
        String token = String.valueOf(request.getOrDefault("token", ""));
        var payment = payments.computeIfAbsent(idempotencyKey, key -> build(key, token, request));
        if (token.contains("UNKNOWN")) {
            throw new IllegalStateException("Timeout simulado ao chamar o Mercado Pago");
        }
        return payment;
    }

    @Override
    public Optional<Map<String, Object>> findPayment(String idempotencyKey) {
        return Optional.ofNullable(payments.get(idempotencyKey));
    }

    private Map<String, Object> build(String key, String token, Map<String, Object> request) {
        boolean rejected = token.contains("REJECTED");
        boolean pending = token.contains("PENDING");
        var now = OffsetDateTime.now(clock);
        String created = now.format(DATE);

        var response = new LinkedHashMap<String, Object>();
        response.put("id", 10_000_000_000L + Math.abs((long) key.hashCode()));
        response.put("date_created", created);
        response.put("date_approved", rejected || pending ? null : now.plusSeconds(1).format(DATE));
        response.put("date_last_updated", created);
        response.put("operation_type", "regular_payment");
        response.put("payment_method_id", request.getOrDefault("payment_method_id", "master"));
        response.put("payment_type_id", "credit_card");
        response.put("status", rejected ? "rejected" : pending ? "in_process" : "approved");
        response.put("status_detail", rejected ? "cc_rejected_other_reason"
                : pending ? "pending_contingency" : "accredited");
        response.put("currency_id", "BRL");
        response.put("description", request.get("description"));
        response.put("transaction_amount", new BigDecimal(String.valueOf(request.get("transaction_amount"))));
        response.put("installments", request.getOrDefault("installments", 1));
        response.put("external_reference", request.get("external_reference"));
        response.put("payer", request.get("payer"));
        response.put("card", Map.of(
                "first_six_digits", "503143",
                "last_four_digits", "6351",
                "expiration_month", 11,
                "expiration_year", 2030,
                "cardholder", Map.of("name", rejected ? "OTHE" : "APRO")));
        return response;
    }
}
