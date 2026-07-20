package com.softtek.inventory.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Datos para el registro de una nueva categoria del catalogo maestro.
 */
public record CategoryRequest(
        @NotBlank(message = "El nombre de la categoria es obligatorio")
        @Size(max = 100, message = "El nombre no puede exceder 100 caracteres")
        String name,

        @NotBlank(message = "El codigo prefijo es obligatorio")
        @Pattern(regexp = "^[A-Za-z]{3}$", message = "El codigo prefijo debe tener exactamente 3 letras")
        String prefixCode
) {
}
