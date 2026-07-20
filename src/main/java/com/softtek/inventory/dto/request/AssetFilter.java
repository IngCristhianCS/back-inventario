package com.softtek.inventory.dto.request;

import com.softtek.inventory.domain.AssetStatus;

import java.math.BigDecimal;

/**
 * Criterios de busqueda para el listado de activos.
 * Todos los campos son opcionales y se combinan con AND.
 */
public record AssetFilter(
        String serialNumber,
        String brandModel,
        Long categoryId,
        AssetStatus status,
        BigDecimal minCost,
        BigDecimal maxCost
) {
}
