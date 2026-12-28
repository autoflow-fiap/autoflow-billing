package com.autoflowbilling.infrastructure.security.service;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.Test;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;

class ServiceTokenServiceTest {
    private static final String SECRET = "unit-test-internal-secret-with-32-bytes!!";

    private static String token(String secret, String audience, String scope, long ttlSeconds) {
        SecretKey key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        Instant now = Instant.now();
        return Jwts.builder().subject("autoflow-atendimento").audience().add(audience).and()
                .claim("scope", scope).issuedAt(Date.from(now))
                .expiration(Date.from(now.plusSeconds(ttlSeconds))).signWith(key).compact();
    }

    @Test
    void acceptsTokenWithAudienceAndScope() {
        var service = new ServiceTokenService(SECRET);
        assertEquals("autoflow-atendimento",
                service.validar(token(SECRET, "autoflow-billing", "billing.internal", 60)).orElseThrow());
    }

    @Test
    void rejectsWrongAudienceScopeSignatureExpiryAndBlankSecret() {
        var service = new ServiceTokenService(SECRET);
        assertTrue(service.validar(token(SECRET, "other", "billing.internal", 60)).isEmpty());
        assertTrue(service.validar(token(SECRET, "autoflow-billing", "other", 60)).isEmpty());
        assertTrue(service.validar(token(SECRET + "x", "autoflow-billing", "billing.internal", 60)).isEmpty());
        assertTrue(service.validar(token(SECRET, "autoflow-billing", "billing.internal", -10)).isEmpty());
        assertTrue(new ServiceTokenService("").validar(
                token(SECRET, "autoflow-billing", "billing.internal", 60)).isEmpty());
    }

    @Test
    void rejectsNullBlankMalformedAndMissingClaims() {
        var service = new ServiceTokenService(SECRET);
        assertTrue(service.validar(null).isEmpty());
        assertTrue(service.validar(" ").isEmpty());
        assertTrue(service.validar("not-a-jwt").isEmpty());

        SecretKey key = Keys.hmacShaKeyFor(SECRET.getBytes(StandardCharsets.UTF_8));
        Instant now = Instant.now();
        String missingExpiration = Jwts.builder().subject("subject")
                .audience().add("autoflow-billing").and()
                .claim("scope", "billing.internal").signWith(key).compact();
        assertTrue(service.validar(missingExpiration).isEmpty());

        String missingSubject = Jwts.builder()
                .audience().add("autoflow-billing").and()
                .claim("scope", "billing.internal")
                .expiration(Date.from(now.plusSeconds(60))).signWith(key).compact();
        assertTrue(service.validar(missingSubject).isEmpty());

        String missingScope = Jwts.builder().subject("subject")
                .audience().add("autoflow-billing").and()
                .expiration(Date.from(now.plusSeconds(60))).signWith(key).compact();
        assertTrue(service.validar(missingScope).isEmpty());
    }
}
