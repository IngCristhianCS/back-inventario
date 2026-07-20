package com.softtek.inventory.security.jwt;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.Map;
import java.util.function.Function;

/**
 * Servicio responsable de emitir y validar tokens JWT.
 */
@Service
public class JwtService {

    private final SecretKey signingKey;
    private final long expirationMs;

    public JwtService(
            @Value("${security.jwt.secret-key}") String secretKey,
            @Value("${security.jwt.expiration-ms}") long expirationMs) {
        this.signingKey = Keys.hmacShaKeyFor(java.util.Base64.getDecoder().decode(secretKey));
        this.expirationMs = expirationMs;
    }


    /**
     * Devuelve el tiempo de expiración del token en milisegundos.
     *
     * @return tiempo de expiración en ms
     */
    public long getExpirationMs() {
        return expirationMs;
    }


    /**
     * Genera un token JWT para el usuario y el rol especificado.
     *
     * @param userDetails detalles del usuario autenticado
     * @param role rol del usuario
     * @return token JWT firmado
     */
    public String generateToken(UserDetails userDetails, String role) {
        Date now = new Date();
        Date expiry = new Date(now.getTime() + expirationMs);

        return Jwts.builder()
                .claims(Map.of("role", role))
                .subject(userDetails.getUsername())
                .issuedAt(now)
                .expiration(expiry)
                .signWith(signingKey)
                .compact();
    }


    /**
     * Extrae el nombre de usuario desde el token JWT.
     *
     * @param token token JWT válido
     * @return nombre de usuario contenido en el token
     */
    public String extractUsername(String token) {
        return extractClaim(token, Claims::getSubject);
    }


    /**
     * Extrae el rol del usuario desde el token JWT.
     *
     * @param token token JWT válido
     * @return rol del usuario contenido en el token
     */
    public String extractRole(String token) {
        return extractClaim(token, claims -> claims.get("role", String.class));
    }

    /**
     * Valida si el token JWT es válido para el usuario dado.
     *
     * @param token token JWT
     * @param userDetails detalles del usuario
     * @return true si el token es válido y no ha expirado
     */
    public boolean isTokenValid(String token, UserDetails userDetails) {
        final String username = extractUsername(token);
        return username.equals(userDetails.getUsername()) && !isTokenExpired(token);
    }

    private boolean isTokenExpired(String token) {
        return extractClaim(token, Claims::getExpiration).before(new Date());
    }

    private <T> T extractClaim(String token, Function<Claims, T> resolver) {
        Claims claims = Jwts.parser()
                .verifyWith(signingKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
        return resolver.apply(claims);
    }
}
