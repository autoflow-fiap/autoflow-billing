package com.autoflowbilling.infrastructure.security.service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Optional;

/**
 * Valida a credencial curta de workload emitida por outro servico (ex.: Atendimento) para as
 * chamadas REST internas. Falha fechada quando o segredo nao esta configurado.
 */
@Service
public class ServiceTokenService {
    public static final String AUDIENCE = "autoflow-billing";
    public static final String SCOPE_INTERNAL = "billing.internal";

    private final String secret;

    public ServiceTokenService(@Value("${app.internal-auth.secret:}") String secret) {
        this.secret = secret == null ? "" : secret;
    }

    public Optional<String> validar(String token) {
        if (secret.getBytes(StandardCharsets.UTF_8).length < 32 || token == null || token.isBlank()) {
            return Optional.empty();
        }
        try {
            SecretKey key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
            Claims claims = Jwts.parser().verifyWith(key).requireAudience(AUDIENCE)
                    .build().parseSignedClaims(token).getPayload();
            if (claims.getExpiration() == null || claims.getSubject() == null) {
                return Optional.empty();
            }
            String scope = claims.get("scope", String.class);
            if (scope == null || !java.util.Arrays.asList(scope.split(" ")).contains(SCOPE_INTERNAL)) {
                return Optional.empty();
            }
            return Optional.of(claims.getSubject());
        } catch (Exception exception) {
            return Optional.empty();
        }
    }
}
