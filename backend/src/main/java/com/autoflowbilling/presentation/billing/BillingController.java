package com.autoflowbilling.presentation.billing;

import com.autoflowbilling.application.service.BillingClosureService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/billing")
public class BillingController {
    private final BillingClosureService closureService;

    public BillingController(BillingClosureService closureService) {
        this.closureService = closureService;
    }

    @GetMapping("/ordens-servico/{ordemServicoId}/situacao-financeira")
    public ResponseEntity<Map<String, Object>> financialState(@PathVariable Long ordemServicoId) {
        var state = closureService.financialState(ordemServicoId);
        return ResponseEntity.ok(Map.of("ordemServicoId", ordemServicoId,
                "status", state.status().name(),
                "obligationId", state.obligationId() == null ? "" : state.obligationId(),
                "attemptId", state.attemptId() == null ? "" : state.attemptId()));
    }

    @GetMapping("/internal/v1/ordens-servico/{ordemServicoId}/situacao-pagamento")
    public ResponseEntity<Map<String, Object>> internalPaymentStatus(@PathVariable Long ordemServicoId) {
        var state = closureService.financialState(ordemServicoId);
        String status = switch (state.status()) {
            case CONFIRMED -> "CONCLUIDO";
            case DECLINED -> "RECUSADO";
            case PENDENTE -> state.obligationId() == null ? "NAO_CRIADO" : "PENDENTE";
            case DESCONHECIDO -> "DESCONHECIDO";
        };
        return ResponseEntity.ok(Map.of("ordemServicoId", ordemServicoId, "status", status));
    }
}
