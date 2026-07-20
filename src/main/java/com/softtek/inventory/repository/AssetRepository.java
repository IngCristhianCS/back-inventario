package com.softtek.inventory.repository;

import com.softtek.inventory.domain.Asset;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/**
 * Repositorio de activos con consultas CRUD y soporte de filtros JPA.
 */
public interface AssetRepository extends JpaRepository<Asset, String>, JpaSpecificationExecutor<Asset> {

    boolean existsBySerialNumberIgnoreCase(String serialNumber);

    boolean existsBySerialNumberIgnoreCaseAndIdNot(String serialNumber, String id);

    /**
     * Obtiene el consecutivo maximo utilizado para un prefijo y anio dado,
     * a partir del folio de inventario. Permite generar el siguiente folio
     * de forma segura evitando huecos por registros eliminados.
     */
    @Query("""
            SELECT COALESCE(MAX(CAST(SUBSTRING(a.inventoryFolio, LENGTH(a.inventoryFolio) - 2, 3) AS integer)), 0)
            FROM Asset a
            WHERE a.inventoryFolio LIKE CONCAT(:prefix, '-', :year, '-%')
            """)
    int findMaxSequence(@Param("prefix") String prefix, @Param("year") String year);
}
