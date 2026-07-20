package com.softtek.inventory.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Activo tecnologico institucional.
 * El identificador tecnico es un UUID y el folio de inventario es el
 * identificador de negocio autogenerado con formato [PREFIJO]-[ANIO]-[CONSECUTIVO].
 */
@Entity
@Table(name = "assets")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Asset {

    /**
     * Identificador tecnico (UUID) del registro.
     */
    @Id
    @Column(name = "id", nullable = false, updatable = false, length = 36)
    private String id;

    /**
     * Folio de inventario de negocio, unico. Ej: LAP-2026-001
     */
    @Column(name = "inventory_folio", nullable = false, unique = true, length = 30)
    private String inventoryFolio;

    @Column(name = "serial_number", nullable = false, unique = true, length = 60)
    private String serialNumber;

    @Column(name = "brand_model", nullable = false, length = 120)
    private String brandModel;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private AssetStatus status;

    @Column(name = "acquisition_cost", nullable = false, precision = 15, scale = 2)
    private BigDecimal acquisitionCost;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;

    @PrePersist
    public void prePersist() {
        if (id == null) {
            id = UUID.randomUUID().toString();
        }
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
    }
}
