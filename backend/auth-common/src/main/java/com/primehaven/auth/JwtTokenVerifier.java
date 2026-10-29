package com.primehaven.auth;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import javax.crypto.SecretKey;

public final class JwtTokenVerifier {

    private final SecretKey signingKey;

    public JwtTokenVerifier(String secret) {
        if (secret == null || secret.isBlank()) {
            throw new IllegalArgumentException("JWT signing secret is required");
        }
        signingKey = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    public Claims parseClaims(String token) {
        return Jwts.parser()
                .verifyWith(signingKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}
