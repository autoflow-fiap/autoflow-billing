package com.autoflowbilling.infrastructure.payment;

import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class SimulatedMercadoPagoGatewayTest {
    private final SimulatedMercadoPagoGateway gateway = new SimulatedMercadoPagoGateway(
            Clock.fixed(Instant.parse("2026-12-19T21:20:00Z"), ZoneId.of("America/Sao_Paulo")));

    private Map<String, Object> request(String token) {
        return Map.of("transaction_amount", "150.00", "token", token, "description", "Servico de manutencao",
                "installments", 1, "payment_method_id", "master", "external_reference", "OS-123",
                "payer", Map.of("email", "cliente@teste.com"));
    }

    @Test
    void approvedPaymentFollowsMercadoPagoResponseShape() {
        var response = gateway.createPayment("key-1", request("TOKEN-APPROVED"));

        assertEquals("approved", response.get("status"));
        assertEquals("accredited", response.get("status_detail"));
        assertEquals("OS-123", response.get("external_reference"));
        assertEquals("2026-12-19T18:20:00.000-03:00", response.get("date_created"));
        assertEquals(response, gateway.createPayment("key-1", request("TOKEN-APPROVED")));
    }

    @Test
    void rejectedAndUnknownScenarios() {
        assertEquals("rejected", gateway.createPayment("key-2", request("TOKEN-REJECTED")).get("status"));

        assertThrows(IllegalStateException.class, () -> gateway.createPayment("key-3", request("TOKEN-UNKNOWN")));
        assertTrue(gateway.findPayment("key-3").isPresent());
        assertTrue(gateway.findPayment("missing").isEmpty());
    }

    @Test
    void pendingScenarioUsesMercadoPagoResponseShapeAndCanBeReconciled() {
        var response = gateway.createPayment("key-pending", request("TOKEN-PENDING"));

        assertEquals("in_process", response.get("status"));
        assertEquals("pending_contingency", response.get("status_detail"));
        assertEquals(response, gateway.findPayment("key-pending").orElseThrow());
    }
}
