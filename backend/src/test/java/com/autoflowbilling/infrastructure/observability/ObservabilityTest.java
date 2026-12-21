package com.autoflowbilling.infrastructure.observability;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.lang.reflect.Method;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ObservabilityTest {
    @Test
    void correlationFilterHandlesHealthInvalidIdAndSelectedRequest() throws Exception {
        var filter = new RequestCorrelationFilter(true);
        var request = mock(HttpServletRequest.class);
        var response = mock(HttpServletResponse.class);
        var chain = mock(FilterChain.class);
        when(request.getRequestURI()).thenReturn("/actuator/health/live");
        when(request.getMethod()).thenReturn("GET");
        when(request.getHeader("X-Request-ID")).thenReturn("invalid id");
        when(response.getStatus()).thenReturn(200);

        filter.doFilter(request, response, chain);

        verify(response).setHeader(eq("X-Request-ID"), argThat(value ->
                value != null && value.matches("[A-Za-z0-9._-]{1,128}")));
        verify(chain).doFilter(request, response);
    }

    @Test
    void correlationFilterValidatesRequestIdsAndFiltersSelectedRoute() throws Exception {
        assertEquals("valid-ID_1", RequestCorrelationFilter.validatedRequestId("valid-ID_1"));
        assertNotEquals("bad/id", RequestCorrelationFilter.validatedRequestId("bad/id"));

        var filter = new RequestCorrelationFilter(true);
        var request = mock(HttpServletRequest.class);
        var response = mock(HttpServletResponse.class);
        var chain = mock(FilterChain.class);
        when(request.getRequestURI()).thenReturn("/clientes/me");
        when(request.getMethod()).thenReturn("GET");
        when(request.getHeader("X-Request-ID")).thenReturn("valid");
        filter.doFilter(request, response, chain);
        verify(chain).doFilter(request, response);
    }

    @Test
    void telemetryRecordsSuccessIntegrationAndOrderEvents() {
        var telemetry = new NewRelicBusinessTelemetry("test", "billing");
        telemetry.recordSuccessfulUseCase("CriarOrdemServicoUseCaseImpl", new Object());
        telemetry.recordSuccessfulUseCase("OutraOperacao", new Object());
        telemetry.recordIntegrationFailure("SQS", "SEND", new IllegalStateException("bad"));
        telemetry.recordIntegrationFailure("SQS", "SEND", null);
        telemetry.recordOrderProcessingFailure("CriarOrdemServicoUseCaseImpl", new RuntimeException());
        telemetry.recordOrderProcessingFailure("OperacaoDesconhecida", new RuntimeException());
    }

    @Test
    void telemetryStageBranchesCoverNullInverseAndValidDurations() throws Exception {
        var telemetry = new NewRelicBusinessTelemetry("test", "billing");
        Method recordStage = NewRelicBusinessTelemetry.class
                .getDeclaredMethod("recordStage", String.class, LocalDateTime.class, LocalDateTime.class);
        recordStage.setAccessible(true);
        var started = LocalDateTime.parse("2026-01-01T10:00:00");

        recordStage.invoke(telemetry, "START", null, started);
        recordStage.invoke(telemetry, "START", started, null);
        recordStage.invoke(telemetry, "START", started, started.minusSeconds(1));
        recordStage.invoke(telemetry, "START", started, started.plusSeconds(90));
    }
}
