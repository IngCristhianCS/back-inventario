package com.softtek.inventory.controller;

import com.softtek.inventory.domain.AssetStatus;
import com.softtek.inventory.dto.request.AssetCreateRequest;
import com.softtek.inventory.dto.request.AssetFilter;
import com.softtek.inventory.dto.request.AssetUpdateRequest;
import com.softtek.inventory.dto.request.StatusChangeRequest;
import com.softtek.inventory.dto.response.ApiResponse;
import com.softtek.inventory.dto.response.AssetResponse;
import com.softtek.inventory.dto.response.PageResponse;
import com.softtek.inventory.dto.response.ReportResponse;
import com.softtek.inventory.service.AssetService;
import com.softtek.inventory.service.ReportService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.security.Principal;

/**
 * Controlador REST que expone los endpoints de gestion de activos.
 * Permite consultas filtradas, CRUD basico y generacion de reportes.
 */
@RestController
@RequestMapping("/api/assets")
@RequiredArgsConstructor
@Tag(name = "Activos", description = "Administracion del inventario de activos tecnologicos")
public class AssetController {

    private final AssetService assetService;
    private final ReportService reportService;

    /**
     * Busca activos aplicando los filtros proporcionados y devuelve una página
     * de resultados con soporte de paginación y ordenamiento.
     *
     * @param serialNumber numero de serie para filtrar (opcional)
     * @param brandModel marca o modelo para filtrar (opcional)
     * @param categoryId id de la categoria para filtrar (opcional)
     * @param status estado del activo para filtrar (opcional)
     * @param minCost coste minimo para el filtro (opcional)
     * @param maxCost coste maximo para el filtro (opcional)
     * @param pageable parametros de paginacion y ordenamiento
     * @return pagina de `AssetResponse` con los activos que cumplen el filtro
     */
    @Operation(summary = "Buscar activos con filtros, paginacion y ordenamiento")
    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<AssetResponse>>> search(
            @RequestParam(required = false) String serialNumber,
            @RequestParam(required = false) String brandModel,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) AssetStatus status,
            @RequestParam(required = false) BigDecimal minCost,
            @RequestParam(required = false) BigDecimal maxCost,
            @PageableDefault(size = 10, sort = "createdAt") Pageable pageable) {

        AssetFilter filter = new AssetFilter(serialNumber, brandModel, categoryId, status, minCost, maxCost);
        PageResponse<AssetResponse> data = assetService.search(filter, pageable);
        return ResponseEntity.ok(new ApiResponse<>(200, "Activos obtenidos correctamente", data));
    }

    /**
     * Obtiene un activo por su identificador tecnico (UUID).
     *
     * @param id identificador del activo
     * @return `AssetResponse` correspondiente al activo
     */
    @Operation(summary = "Obtener un activo por su identificador tecnico (UUID)")
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<AssetResponse>> findById(@PathVariable String id) {
        return ResponseEntity.ok(new ApiResponse<>(200, "Activo obtenido correctamente", assetService.findById(id)));
    }

    /**
     * Crea un nuevo activo en el inventario. Requiere rol `ADMIN`.
     *
     * @param request datos necesarios para crear el activo
     * @return `AssetResponse` del activo creado
     */
    @Operation(summary = "Registrar un nuevo activo (solo ADMIN)")
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public ResponseEntity<ApiResponse<AssetResponse>> create(@Valid @RequestBody AssetCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ApiResponse<>(201, "Activo creado correctamente", assetService.create(request)));
    }

    @Operation(summary = "Actualizar un activo existente (solo ADMIN)")
    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}")
    /**
     * Actualiza un activo existente identificado por su UUID. Requiere rol `ADMIN`.
     *
     * @param id identificador del activo a actualizar
     * @param request datos de actualizacion del activo
     * @return `AssetResponse` con los datos actualizados
     */
    public ResponseEntity<ApiResponse<AssetResponse>> update(
            @PathVariable String id,
            @Valid @RequestBody AssetUpdateRequest request) {
        return ResponseEntity.ok(new ApiResponse<>(200, "Activo actualizado correctamente", assetService.update(id, request)));
    }

    @Operation(summary = "Cambiar el estado de un activo (solo ADMIN)")
    @PreAuthorize("hasRole('ADMIN')")
    @PatchMapping("/{id}/status")
    /**
     * Cambia el estado de un activo (por ejemplo: ASIGNADO, DISPONIBLE, BAJA).
     * Requiere rol `ADMIN`.
     *
     * @param id identificador del activo
     * @param request petición que contiene el nuevo estado
     * @return `AssetResponse` del activo con el estado actualizado
     */
    public ResponseEntity<ApiResponse<AssetResponse>> changeStatus(
            @PathVariable String id,
            @Valid @RequestBody StatusChangeRequest request) {
        return ResponseEntity.ok(new ApiResponse<>(200, "Estado actualizado correctamente", assetService.changeStatus(id, request.newStatus())));
    }

    /**
     * Genera un reporte en formato ZIP (por ejemplo Excel + auditoria) y lo
     * devuelve como `ReportResponse`. El reporte se genera según los filtros
     * proporcionados y registra el usuario solicitante.
     *
     * @param serialNumber numero de serie para filtrar (opcional)
     * @param brandModel marca o modelo para filtrar (opcional)
     * @param categoryId id de la categoria para filtrar (opcional)
     * @param status estado del activo para filtrar (opcional)
     * @param minCost coste minimo para el filtro (opcional)
     * @param maxCost coste maximo para el filtro (opcional)
     * @param principal informacion del usuario que solicita el reporte
     * @return `ReportResponse` con el reporte generado
     */
    @Operation(summary = "Generar reporte ZIP (Excel + auditoria) en Base64 segun filtros")
    @GetMapping("/report")
    public ResponseEntity<ApiResponse<ReportResponse>> generateReport(
            @RequestParam(required = false) String serialNumber,
            @RequestParam(required = false) String brandModel,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) AssetStatus status,
            @RequestParam(required = false) BigDecimal minCost,
            @RequestParam(required = false) BigDecimal maxCost,
            Principal principal) {

        AssetFilter filter = new AssetFilter(serialNumber, brandModel, categoryId, status, minCost, maxCost);
        String requestedBy = principal != null ? principal.getName() : "anonimo";
        return ResponseEntity.ok(reportService.generateReport(filter, requestedBy));
    }
}
