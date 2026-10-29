package com.primehaven.gateway;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class JwtServiceTest {

    @Test
    void shouldGenerateAndValidateToken() {
        JwtService jwtService = new JwtService();
        jwtService.setSecret("PrimeHavenJWTSecretKeyForDevelopmentUseOnly");
        jwtService.setExpirationMs(3600000L);

        String token = jwtService.generateToken("user@example.com", "USER");

        assertNotNull(token);
        assertTrue(token.startsWith("eyJ"));
        assertTrue(jwtService.validateToken(token));
        assertEquals("user@example.com", jwtService.parseClaims(token).getSubject());
    }
}
