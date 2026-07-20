package com.softtek.inventory.dto.response;

/**
 * Contenido del reporte ZIP generado en memoria y codificado en Base64.
 */
public record ReportResponse(
        String fileName,
        String fileBase64
) {
}
