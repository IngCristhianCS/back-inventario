package com.softtek.inventory.service;

import com.softtek.inventory.domain.Asset;
import com.softtek.inventory.dto.request.AssetFilter;
import com.softtek.inventory.dto.response.ApiResponse;
import com.softtek.inventory.dto.response.ReportResponse;
import com.softtek.inventory.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Base64;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

/**
 * Genera un archivo ZIP en memoria a partir de los filtros aplicados, con:
 *   - Excel: listado de activos resultantes.
 *   - Auditoria: archivo de texto con metadatos de la exportacion.
 * El ZIP se codifica en Base64 y se entrega dentro de una respuesta JSON.
 */
@Service
@RequiredArgsConstructor
public class ReportService {

    private static final DateTimeFormatter TS = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final String[] HEADERS = {
            "Folio", "Numero de Serie", "Marca / Modelo", "Categoria",
            "Estado", "Costo Adquisicion", "Fecha de Ingreso"
    };

    private final AssetService assetService;

    /**
     * Genera un reporte ZIP codificado en Base64 según los filtros aplicados.
     *
     * @param filter los criterios de búsqueda de activos
     * @param requestedBy el usuario que solicita el reporte
     * @return la respuesta con el archivo generado
     */
    @Transactional(readOnly = true)
    public ApiResponse<ReportResponse> generateReport(AssetFilter filter, String requestedBy) {
        List<Asset> assets = assetService.searchEntities(filter);
        try {
            byte[] excelBytes = buildExcel(assets);
            String auditText = buildAudit(requestedBy, assets.size());
            byte[] zipBytes = buildZip(excelBytes, auditText);
            String base64 = Base64.getEncoder().encodeToString(zipBytes);

            ReportResponse payload = new ReportResponse("inventario.zip", base64);
            return new ApiResponse<>(200, "Reporte generado correctamente", payload);
        } catch (IOException ex) {
            throw new BusinessException("No fue posible generar el reporte: " + ex.getMessage());
        }
    }

    private byte[] buildExcel(List<Asset> assets) throws IOException {
        try (Workbook workbook = new XSSFWorkbook();
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {

            Sheet sheet = workbook.createSheet("Inventario");

            CellStyle headerStyle = workbook.createCellStyle();
            Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerStyle.setFont(headerFont);

            Row header = sheet.createRow(0);
            for (int i = 0; i < HEADERS.length; i++) {
                Cell cell = header.createCell(i);
                cell.setCellValue(HEADERS[i]);
                cell.setCellStyle(headerStyle);
            }

            int rowIdx = 1;
            for (Asset asset : assets) {
                Row row = sheet.createRow(rowIdx++);
                row.createCell(0).setCellValue(asset.getInventoryFolio());
                row.createCell(1).setCellValue(asset.getSerialNumber());
                row.createCell(2).setCellValue(asset.getBrandModel());
                row.createCell(3).setCellValue(asset.getCategory().getName());
                row.createCell(4).setCellValue(asset.getStatus().getLabel());
                row.createCell(5).setCellValue(
                        asset.getAcquisitionCost() != null ? asset.getAcquisitionCost().doubleValue() : 0d);
                row.createCell(6).setCellValue(
                        asset.getCreatedAt() != null ? asset.getCreatedAt().format(TS) : "");
            }

            for (int i = 0; i < HEADERS.length; i++) {
                sheet.autoSizeColumn(i);
            }

            workbook.write(out);
            return out.toByteArray();
        }
    }

    private String buildAudit(String requestedBy, int total) {
        return """
                REPORTE DE INVENTARIO DE ACTIVOS TECNOLOGICOS
                ============================================
                Fecha y hora de generacion : %s
                Usuario solicitante        : %s
                Total de registros         : %d
                """.formatted(LocalDateTime.now().format(TS), requestedBy, total);
    }

    private byte[] buildZip(byte[] excelBytes, String auditText) throws IOException {
        try (ByteArrayOutputStream out = new ByteArrayOutputStream();
             ZipOutputStream zip = new ZipOutputStream(out)) {

            zip.putNextEntry(new ZipEntry("inventario.xlsx"));
            zip.write(excelBytes);
            zip.closeEntry();

            zip.putNextEntry(new ZipEntry("auditoria.txt"));
            zip.write(auditText.getBytes(StandardCharsets.UTF_8));
            zip.closeEntry();

            zip.finish();
            return out.toByteArray();
        }
    }
}
