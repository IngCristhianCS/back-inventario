package com.softtek.inventory.mapper;

import com.softtek.inventory.domain.Category;
import com.softtek.inventory.dto.response.CategoryResponse;
import org.springframework.stereotype.Component;

/**
 * Convierte entidades `Category` a respuestas DTO `CategoryResponse`.
 */
@Component
public class CategoryMapper {

    public CategoryResponse toResponse(Category category) {
        return new CategoryResponse(
                category.getId(),
                category.getName(),
                category.getPrefixCode()
        );
    }
}
