package com.autoflowbilling.application.gateway;

import java.util.Map;
import java.util.Optional;

/**
 * Fronteira com o Mercado Pago. O contrato segue POST /v1/payments
 * (header X-Idempotency-Key e corpo com transaction_amount, token, payer etc.)
 * e responde no formato da API real.
 */
public interface MercadoPagoGateway {

    /** Lança RuntimeException quando o resultado é desconhecido (timeout/falha de rede). */
    Map<String, Object> createPayment(String idempotencyKey, Map<String, Object> request);

    /** Consulta o pagamento criado com a chave de idempotência, para reconciliação. */
    Optional<Map<String, Object>> findPayment(String idempotencyKey);
}
