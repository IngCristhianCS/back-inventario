package com.softtek.inventory.service;

import com.softtek.inventory.domain.Category;
import com.softtek.inventory.dto.request.CategoryRequest;
import com.softtek.inventory.dto.response.CategoryResponse;
import com.softtek.inventory.exception.BusinessException;
import com.softtek.inventory.exception.ResourceNotFoundException;
import com.softtek.inventory.mapper.CategoryMapper;
import com.softtek.inventory.repository.CategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Servicio de negocio para administrar categorías de activos.
 */
@Service
@RequiredArgsConstructor
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final CategoryMapper categoryMapper;

    /**
     * Obtiene todas las categorías disponibles.
     *
     * @return lista de categorías en formato DTO
     */
    @Transactional(readOnly = true)
    public List<CategoryResponse> findAll() {
        return categoryRepository.findAll().stream()
                .map(categoryMapper::toResponse)
                .toList();
    }

    /**
     * Recupera una categoría por su identificador.
     *
     * @param id el identificador de la categoría
     * @return la categoría encontrada
     */
    @Transactional(readOnly = true)
    public Category getEntity(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No existe la categoria con id " + id));
    }

    /**
     * Crea una nueva categoría si no existe otra con el mismo nombre o prefijo.
     *
     * @param request los datos de la nueva categoría
     * @return la categoría creada
     */
    @Transactional
    public CategoryResponse create(CategoryRequest request) {
        String prefix = request.prefixCode().toUpperCase();

        if (categoryRepository.existsByNameIgnoreCase(request.name())) {
            throw new BusinessException("Ya existe una categoria con el nombre " + request.name());
        }
        if (categoryRepository.existsByPrefixCodeIgnoreCase(prefix)) {
            throw new BusinessException("Ya existe una categoria con el prefijo " + prefix);
        }

        Category category = Category.builder()
                .name(request.name())
                .prefixCode(prefix)
                .build();

        return categoryMapper.toResponse(categoryRepository.save(category));
    }
}
