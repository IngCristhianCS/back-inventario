package com.softtek.inventory.repository;

import com.softtek.inventory.domain.Category;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/**
 * Repositorio de categorias con busqueda por codigo y verificacion de existencia.
 */
public interface CategoryRepository extends JpaRepository<Category, Long> {

    Optional<Category> findByPrefixCodeIgnoreCase(String prefixCode);

    boolean existsByPrefixCodeIgnoreCase(String prefixCode);

    boolean existsByNameIgnoreCase(String name);
}
