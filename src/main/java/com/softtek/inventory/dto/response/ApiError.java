package com.softtek.inventory.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Formato uniforme de respuesta de error para toda la aplicacion.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ApiError(
        LocalDateTime timestamp,
        int status,
        String error,
        String message,
        String path,
        List<FieldValidationError> errors
) {
    /**
     * Representa un error de validación de campo individual.
     *
     * @param field nombre del campo con error
     * @param message mensaje de validación asociado
     */
    public record FieldValidationError(String field, String message) {
    }
}
