package com.movieexplorer.movieexplorerapi.security;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JwtServiceTest {

    private static final String TEST_SECRET = "test-secret-key-for-movie-explorer-jwt-unit-tests-2026";

    @Test
    void generateAndValidateTokenSucceeds() {
        JwtService jwtService = new JwtService(TEST_SECRET, 60000);

        String token = jwtService.generateToken("karthik", 1L, "USER");

        assertEquals("karthik", jwtService.extractUsername(token));
        assertTrue(jwtService.isTokenValid(token, "karthik"));
        assertFalse(jwtService.isTokenValid(token, "otheruser"));
    }

    @Test
    void tamperedTokenIsRejected() {
        JwtService jwtService = new JwtService(TEST_SECRET, 60000);
        String token = jwtService.generateToken("karthik", 1L, "USER");
        String tampered = token.substring(0, token.length() - 2) + "xx";

        assertNull(jwtService.extractUsername(tampered));
        assertFalse(jwtService.isTokenValid(tampered, "karthik"));
    }

    @Test
    void expiredTokenIsRejected() {
        JwtService jwtService = new JwtService(TEST_SECRET, -1000);
        String token = jwtService.generateToken("karthik", 1L, "USER");

        assertNull(jwtService.extractUsername(token));
        assertFalse(jwtService.isTokenValid(token, "karthik"));
    }
}
