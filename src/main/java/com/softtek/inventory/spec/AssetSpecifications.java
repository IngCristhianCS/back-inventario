package com.softtek.inventory.spec;

import com.softtek.inventory.domain.Asset;
import com.softtek.inventory.dto.request.AssetFilter;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * Construye de forma dinamica los criterios de busqueda (Criteria API)
 * a partir de un {@link AssetFilter}. Cada filtro presente agrega un
 * predicado combinado con AND.
 */
public final class AssetSpecifications {

    private AssetSpecifications() {
    }

    /**
     * Construye una especificación JPA a partir de los filtros de activo.
     *
     * @param filter criterios de busqueda de activos
     * @return especificación usada por el repositorio
     */
    public static Specification<Asset> withFilter(AssetFilter filter) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (StringUtils.hasText(filter.serialNumber())) {
                predicates.add(cb.like(cb.lower(root.get("serialNumber")),
                        "%" + filter.serialNumber().toLowerCase() + "%"));
            }

            if (StringUtils.hasText(filter.brandModel())) {
                predicates.add(cb.like(cb.lower(root.get("brandModel")),
                        "%" + filter.brandModel().toLowerCase() + "%"));
            }

            if (filter.categoryId() != null) {
                predicates.add(cb.equal(root.get("category").get("id"), filter.categoryId()));
            }

            if (filter.status() != null) {
                predicates.add(cb.equal(root.get("status"), filter.status()));
            }

            if (filter.minCost() != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("acquisitionCost"), filter.minCost()));
            }

            if (filter.maxCost() != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("acquisitionCost"), filter.maxCost()));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}
