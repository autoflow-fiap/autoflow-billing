package com.autoflowbilling.domain.billing;

public record FinancialState(PaymentStatus status, String obligationId, String attemptId) {
    public static FinancialState naoCriado() {
        return new FinancialState(PaymentStatus.PENDENTE, null, null);
    }

    public static FinancialState concluido(String obligationId) {
        return new FinancialState(PaymentStatus.CONFIRMED, obligationId, null);
    }
}
