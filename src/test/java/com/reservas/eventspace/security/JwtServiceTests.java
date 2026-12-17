package com.reservas.eventspace.security;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

class JwtServiceTests {
    private static final String SECRET = "jwt-test-secret-with-at-least-thirty-two-bytes";

    @Test
    void generatesAndReadsSignedTokens() {
        JwtService service = new JwtService(SECRET, 120);
        String token = service.generarToken("user-123");

        assertThat(service.obtenerIdUsuario(token)).isEqualTo("user-123");
    }

    @Test
    void rejectsMalformedTokens() {
        JwtService service = new JwtService(SECRET, 120);

        assertThat(service.obtenerIdUsuario("not-a-jwt")).isNull();
    }

    @Test
    void rejectsInvalidTokenLifetimes() {
        assertThatThrownBy(() -> new JwtService(SECRET, 0))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("mayor que cero");
        assertThatThrownBy(() -> new JwtService(SECRET, Long.MAX_VALUE))
                .isInstanceOf(ArithmeticException.class);
    }
}
