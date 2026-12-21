package com.autoflowbilling.infrastructure.security;

import com.autoflowbilling.infrastructure.security.service.JwtService;
import com.autoflowbilling.infrastructure.security.service.ServiceTokenService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class JwtAuthenticationFilterTest {
    @AfterEach
    void clearContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void authenticatesInternalServiceToken() throws Exception {
        var jwt = mock(JwtService.class);
        var tokens = mock(ServiceTokenService.class);
        when(tokens.validar("service-token")).thenReturn(Optional.of("orders"));
        var filter = new JwtAuthenticationFilter(jwt, tokens);
        var request = mock(HttpServletRequest.class);
        var response = mock(HttpServletResponse.class);
        var chain = mock(FilterChain.class);
        when(request.getHeader("Authorization")).thenReturn("Bearer service-token");
        when(request.getRequestURI()).thenReturn("/billing/internal/v1/status");

        filter.doFilter(request, response, chain);

        assertNotNull(SecurityContextHolder.getContext().getAuthentication());
        verify(chain).doFilter(request, response);
    }

    @Test
    void authenticatesJwtWithRoleAndPassesWithoutBearer() throws Exception {
        var jwt = mock(JwtService.class);
        var tokens = mock(ServiceTokenService.class);
        when(jwt.tokenValido("jwt-token")).thenReturn(true);
        when(jwt.extrairRole("jwt-token")).thenReturn("ADMIN");
        when(jwt.extrairCpfCnpj("jwt-token")).thenReturn("123");
        var filter = new JwtAuthenticationFilter(jwt, tokens);
        var request = mock(HttpServletRequest.class);
        var response = mock(HttpServletResponse.class);
        var chain = mock(FilterChain.class);
        when(request.getHeader("Authorization")).thenReturn("Bearer jwt-token");
        when(request.getRequestURI()).thenReturn("/orcamentos");

        filter.doFilter(request, response, chain);
        assertEquals("123", SecurityContextHolder.getContext().getAuthentication().getPrincipal());

        SecurityContextHolder.clearContext();
        when(request.getHeader("Authorization")).thenReturn(null);
        filter.doFilter(request, response, chain);
        assertNull(SecurityContextHolder.getContext().getAuthentication());
    }

    @Test
    void jwtWithoutRoleUsesAuthoritiesEmpty() throws Exception {
        var jwt = mock(JwtService.class);
        var filter = new JwtAuthenticationFilter(jwt, mock(ServiceTokenService.class));
        var request = mock(HttpServletRequest.class);
        var response = mock(HttpServletResponse.class);
        var chain = mock(FilterChain.class);
        when(request.getHeader("Authorization")).thenReturn("Bearer jwt");
        when(request.getRequestURI()).thenReturn("/orcamentos");
        when(jwt.tokenValido("jwt")).thenReturn(true);
        when(jwt.extrairRole("jwt")).thenReturn(null);
        when(jwt.extrairCpfCnpj("jwt")).thenReturn("cpf");

        filter.doFilter(request, response, chain);
        assertEquals("cpf", SecurityContextHolder.getContext().getAuthentication().getPrincipal());
    }
}
