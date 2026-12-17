package com.reservas.eventspace.security;

import java.nio.charset.StandardCharsets;
import java.util.Date;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

/** Crea y lee los tokens de sesión. */
@Component
public class JwtService {
    private final SecretKey key;
    private final long duracion;

    public JwtService(
        @Value("${app.jwt.secret}") String secret,
        @Value("${app.jwt.expiration-minutes:120}") long minutos
    ) {
        this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        if (minutos <= 0) {
            throw new IllegalArgumentException("La duración del token debe ser mayor que cero.");
        }
        this.duracion = Math.multiplyExact(minutos, 60_000L);
    }

    public String generarToken(String idUsuario) {
        Date ahora = new Date();

        return Jwts.builder()
                .subject(idUsuario)
                .issuedAt(ahora)
                .expiration(new Date(Math.addExact(ahora.getTime(), this.duracion)))
                .signWith(this.key)
                .compact();
    }

    /** Devuelve el id del usuario, o null si el token es inválido o venció. */
    public String obtenerIdUsuario(String token) {
        try {
            return Jwts.parser()
                    .verifyWith(this.key)
                    .build()
                    .parseSignedClaims(token)
                    .getPayload()
                    .getSubject();
        } catch (JwtException | IllegalArgumentException exception) {
            return null;
        }
    }
}