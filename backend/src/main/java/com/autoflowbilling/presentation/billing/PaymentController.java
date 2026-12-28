package com.autoflowbilling.presentation.billing;

import com.autoflowbilling.application.service.PaymentService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/billing/ordens-servico")
public class PaymentController {
    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @PostMapping("/{ordemServicoId}/tentativas-pagamento")
    public ResponseEntity<Map<String, Object>> createAttempt(
            @PathVariable Long ordemServicoId,
            @RequestHeader("Idempotency-Key") String attemptKey,
            @RequestBody(required = false) PaymentService.CardData card) {
        return ResponseEntity.ok(paymentService.startAttempt(ordemServicoId, attemptKey, card));
    }

    @PostMapping("/tentativas-pagamento/{attemptId}/reconciliar")
    public ResponseEntity<Map<String, Object>> reconcile(@PathVariable Long attemptId) {
        return ResponseEntity.ok(paymentService.reconcile(attemptId));
    }
}
