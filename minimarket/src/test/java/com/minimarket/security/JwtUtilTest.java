package com.minimarket.security;

import com.minimarket.security.util.JwtUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Pruebas Unitarias - JwtUtil")
class JwtUtilTest {

    private JwtUtil jwtUtil;

    @BeforeEach
    void setUp() {
        jwtUtil = new JwtUtil();
    }

    @Test
    @DisplayName("generateToken debe crear un token JWT v\u00e1lido")
    void testGenerateToken() {
        String token = jwtUtil.generateToken("admin");
        assertNotNull(token);
        assertFalse(token.isEmpty());
        assertTrue(token.split("\\.").length == 3, "Un JWT debe tener 3 partes separadas por puntos");
    }

    @Test
    @DisplayName("getUsernameFromToken debe extraer el usuario correcto")
    void testGetUsernameFromToken() {
        String token = jwtUtil.generateToken("admin");
        String username = jwtUtil.getUsernameFromToken(token);
        assertEquals("admin", username);
    }

    @Test
    @DisplayName("validateToken debe aceptar un token v\u00e1lido")
    void testValidateTokenValido() {
        String token = jwtUtil.generateToken("cajero");
        assertTrue(jwtUtil.validateToken(token));
    }

    @Test
    @DisplayName("validateToken debe rechazar un token inv\u00e1lido")
    void testValidateTokenInvalido() {
        assertFalse(jwtUtil.validateToken("token-invalido"));
        assertFalse(jwtUtil.validateToken(""));
        assertFalse(jwtUtil.validateToken("a.b.c"));
    }

    @Test
    @DisplayName("generateToken debe generar tokens distintos para distintos usuarios")
    void testTokensDistintos() {
        String token1 = jwtUtil.generateToken("admin");
        String token2 = jwtUtil.generateToken("cajero");
        assertNotEquals(token1, token2);
    }
}
