package com.softtek.inventory.dto.response;

/**
 * Representacion de una categoria expuesta al cliente.
 */
public record CategoryResponse(
        Long id,
        String name,
        String prefixCode
) {
}
