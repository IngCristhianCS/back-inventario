package com.softtek.inventory.exception;

import com.softtek.inventory.domain.AssetStatus;

/**
 * Se lanza cuando se intenta una transicion de estado no permitida.
 */
public class InvalidStateTransitionException extends RuntimeException {
    public InvalidStateTransitionException(AssetStatus from, AssetStatus to) {
        super("Transicion de estado no permitida: " + from.getLabel() + " -> " + to.getLabel());
    }
}
