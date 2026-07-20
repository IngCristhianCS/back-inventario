package com.softtek.inventory.exception;

/**
 * Se lanza cuando se viola una regla de negocio (ej. serie duplicada,
 * datos inconsistentes) que no corresponde a un error de validacion de formato.
 */
public class BusinessException extends RuntimeException {
    public BusinessException(String message) {
        super(message);
    }
}
