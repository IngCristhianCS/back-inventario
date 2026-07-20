package com.softtek.inventory.dto.request;

import jakarta.validation.constraints.NotBlank;

/**
 * Credenciales para la autenticacion y emision de token JWT.
 */
public record LoginRequest(
        @NotBlank(message = "El usuario es obligatorio")
        String username,

        @NotBlank(message = "La contrasena es obligatoria")
        String password
) {
}
