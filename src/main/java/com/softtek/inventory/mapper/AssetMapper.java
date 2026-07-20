package com.softtek.inventory.mapper;

import com.softtek.inventory.domain.Asset;
import com.softtek.inventory.dto.response.AssetResponse;
import org.springframework.stereotype.Component;

/**
 * Convierte entidades `Asset` a respuestas DTO `AssetResponse`.
 */
@Component
public class AssetMapper {

    public AssetResponse toResponse(Asset asset) {
        return new AssetResponse(
                asset.getId(),
                asset.getInventoryFolio(),
                asset.getSerialNumber(),
                asset.getBrandModel(),
                asset.getStatus(),
                asset.getStatus().getLabel(),
                asset.getAcquisitionCost(),
                asset.getCreatedAt(),
                asset.getCategory().getId(),
                asset.getCategory().getName()
        );
    }
}
