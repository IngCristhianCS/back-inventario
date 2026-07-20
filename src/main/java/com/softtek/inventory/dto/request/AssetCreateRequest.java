package com.softtek.inventory.dto.request;

import com.softtek.inventory.validation.ConfiguredPattern;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

/**
 * Datos para el registro de un nuevo activo.
 * El folio de inventario NO se recibe: se genera automaticamente en la capa de negocio.
 */
public record AssetCreateRequest(
        @NotBlank(message = "El numero de serie es obligatorio")
        @Size(max = 60, message = "El numero de serie no puede exceder 60 caracteres")
        @ConfiguredPattern(field = "serialNumber")
        String serialNumber,

        @NotBlank(message = "La marca / modelo es obligatoria")
        @Size(max = 120, message = "La marca / modelo no puede exceder 120 caracteres")
        @ConfiguredPattern(field = "brandModel")
        String brandModel,

        @NotNull(message = "El costo de adquisicion es obligatorio")
        @DecimalMin(value = "0.0", inclusive = true, message = "El costo de adquisicion no puede ser negativo")
        BigDecimal acquisitionCost,

        @NotNull(message = "La categoria es obligatoria")
        Long categoryId
) {
}
