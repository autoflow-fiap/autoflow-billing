package com.autoflowbilling.infrastructure.security;

import com.autoflowbilling.infrastructure.security.service.JwtService;
import com.autoflowbilling.infrastructure.security.service.ServiceTokenService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {
    static final String INTERNAL_PREFIX = "/billing/internal/";

    private final JwtService jwtService;
    private final ServiceTokenService serviceTokenService;

    public JwtAuthenticationFilter(JwtService jwtService, ServiceTokenService serviceTokenService) {
        this.jwtService = jwtService;
        this.serviceTokenService = serviceTokenService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {
        String header = request.getHeader("Authorization");
        if (header != null && header.startsWith("Bearer ")) {
            String token = header.substring(7).trim();
            if (request.getRequestURI().startsWith(INTERNAL_PREFIX)) {
                serviceTokenService.validar(token).ifPresent(service -> authenticate(service,
                        List.of(new SimpleGrantedAuthority("SCOPE_" + ServiceTokenService.SCOPE_INTERNAL))));
            } else if (jwtService.tokenValido(token)) {
                String role = jwtService.extrairRole(token);
                authenticate(jwtService.extrairCpfCnpj(token), role == null ? List.of()
                        : List.of(new SimpleGrantedAuthority("ROLE_" + role)));
            }
        }
        chain.doFilter(request, response);
    }

    private void authenticate(String principal, List<SimpleGrantedAuthority> authorities) {
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(principal, null, authorities));
    }
}
