package com.softtek.inventory.dto.response;

/**
 * Respuesta estándar para los controladores del backend.
 *
 * @param status código de estado de la operación
 * @param message mensaje descriptivo de la respuesta
 * @param data contenido de la respuesta
 * @param <T> tipo del contenido
 */
public record ApiResponse<T>(int status, String message, T data) {
}
