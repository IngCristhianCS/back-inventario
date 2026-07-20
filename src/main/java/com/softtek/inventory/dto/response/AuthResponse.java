package com.softtek.inventory.dto.response;

/**
 * Token JWT emitido tras una autenticacion exitosa.
 */
public record AuthResponse(
        String token,
        String tokenType,
        String username,
        String role,
        long expiresInMs
) {
    /**
     * Crea la respuesta de autenticación con token Bearer.
     *
     * @param token token JWT
     * @param username nombre de usuario
     * @param role rol del usuario
     * @param expiresInMs tiempo de expiración en ms
     * @return respuesta de autenticación
     */
    public static AuthResponse bearer(String token, String username, String role, long expiresInMs) {
        return new AuthResponse(token, "Bearer", username, role, expiresInMs);
    }
}
