package com.softtek.inventory.dto.request;

import com.softtek.inventory.domain.AssetStatus;
import jakarta.validation.constraints.NotNull;

/**
 * Solicitud de cambio de estado de un activo.
 */
public record StatusChangeRequest(
        @NotNull(message = "El nuevo estado es obligatorio")
        AssetStatus newStatus
) {
}
