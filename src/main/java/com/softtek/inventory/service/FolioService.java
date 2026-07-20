package com.softtek.inventory.service;

import com.softtek.inventory.domain.Category;
import com.softtek.inventory.repository.AssetRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Year;

/**
 * Genera el folio de inventario con formato [PREFIJO]-[ANIO]-[CONSECUTIVO].
 * El consecutivo se calcula por prefijo y anio en curso (ej. LAP-2026-001).
 */
@Service
@RequiredArgsConstructor
public class FolioService {

    private final AssetRepository assetRepository;

    /**
     * Genera el folio de inventario según prefijo y año actual.
     *
     * @param category la categoría del activo
     * @return folio generado
     */
    public String generateFolio(Category category) {
        String prefix = category.getPrefixCode().toUpperCase();
        String year = String.valueOf(Year.now().getValue());

        int nextSequence = assetRepository.findMaxSequence(prefix, year) + 1;

        return String.format("%s-%s-%03d", prefix, year, nextSequence);
    }
}
