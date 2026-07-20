package com.softtek.inventory.dto.response;

import java.util.List;

import org.springframework.data.domain.Page;

/**
 * Envoltura de paginacion estandar para respuestas de listado.
 */
public record PageResponse<T>(
        List<T> content,
        int page,
        int size,
        long totalElements,
        int totalPages,
        boolean first,
        boolean last
) {
    /**
     * Crea una respuesta de paginación estandar a partir de una página de Spring Data.
     *
     * @param page página de resultados
     * @return respuesta de paginación con metadata
     */
    public static <T> PageResponse<T> from(Page<T> page) {
        return new PageResponse<>(
                page.getContent(),
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages(),
                page.isFirst(),
                page.isLast()
        );
    }
}
