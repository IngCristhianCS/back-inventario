package com.softtek.inventory.controller;

import com.softtek.inventory.dto.request.CategoryRequest;
import com.softtek.inventory.dto.response.ApiResponse;
import com.softtek.inventory.dto.response.CategoryResponse;
import com.softtek.inventory.service.CategoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Controlador de categorias que permite listar y crear categorias de activos.
 */
@RestController
@RequestMapping("/api/categories")
@RequiredArgsConstructor
@Tag(name = "Categorias", description = "Catalogo maestro de categorias")
public class CategoryController {

    private final CategoryService categoryService;

    /**
     * Lista todas las categorias disponibles en el sistema.
     *
     * @return lista de `CategoryResponse` con todas las categorias
     */
    @Operation(summary = "Listar todas las categorias")
    @GetMapping
    public ResponseEntity<ApiResponse<List<CategoryResponse>>> findAll() {
        return ResponseEntity.ok(new ApiResponse<>(200, "Categorias obtenidas correctamente", categoryService.findAll()));
    }

    /**
     * Crea una nueva categoria en el sistema. Requiere rol `ADMIN`.
     *
     * @param request datos necesarios para crear la categoria
     * @return `CategoryResponse` de la categoria creada
     */
    @Operation(summary = "Registrar una nueva categoria (solo ADMIN)")
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public ResponseEntity<ApiResponse<CategoryResponse>> create(@Valid @RequestBody CategoryRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ApiResponse<>(201, "Categoria creada correctamente", categoryService.create(request)));
    }
}
