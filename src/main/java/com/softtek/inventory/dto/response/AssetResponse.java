package com.softtek.inventory.dto.response;

import com.softtek.inventory.domain.AssetStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Representacion de un activo expuesta al cliente. Incluye el nombre de la
 * categoria asociada para evitar consultas adicionales desde el front-end.
 */
public record AssetResponse(
        String id,
        String inventoryFolio,
        String serialNumber,
        String brandModel,
        AssetStatus status,
        String statusLabel,
        BigDecimal acquisitionCost,
        LocalDateTime createdAt,
        Long categoryId,
        String categoryName
) {
}
