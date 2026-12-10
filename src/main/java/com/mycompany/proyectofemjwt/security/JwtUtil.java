package com.mycompany.proyectofemjwt.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import javax.crypto.SecretKey;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class JwtUtil {

    @Value("${jwt.secret}")
    private String secret;

    @Value("${jwt.expiration.minutos}")
    private long expirationMinutos;

    private SecretKey getSigningKey() {
        return Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    public String generarToken(String documento, String nombreCompleto, String cargo) {
        Date ahora = new Date();
        Date expiracion = new Date(ahora.getTime() + (expirationMinutos * 60 * 1000));

        String rol = mapearRol(cargo);

        return Jwts.builder()
                .subject(documento)
                .claim("nombre", nombreCompleto)
                .claim("cargo", cargo)
                .claim("rol", rol)
                .issuedAt(ahora)
                .expiration(expiracion)
                .signWith(getSigningKey())
                .compact();
    }

    /**
     * Mapea el nombre del cargo a un rol de Spring Security (sin prefijo
     * ROLE_).
     */
    private String mapearRol(String cargo) {
        if (cargo == null) {
            return "EMPLEADO";
        }
        String c = cargo.toLowerCase();
        if (c.contains("gerente")) {
            return "GERENTE";
        }
        if (c.contains("admin") || c.contains("administrador")) {
            return "ADMIN";
        }
        return "EMPLEADO";
    }

    public boolean validarToken(String token) {
        try {
            obtenerClaims(token);
            return true;
        } catch (JwtException | IllegalArgumentException ex) {
            return false;
        }
    }

    public String obtenerDocumento(String token) {
        return obtenerClaims(token).getSubject();
    }

    public String obtenerRol(String token) {
        return obtenerClaims(token).get("rol", String.class);
    }

    public String obtenerNombre(String token) {
        return obtenerClaims(token).get("nombre", String.class);
    }

    private Claims obtenerClaims(String token) {
        return Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}
