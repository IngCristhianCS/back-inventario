package com.softtek.inventory.domain;

/**
 * Estados operativos permitidos para un activo tecnologico.
 */
public enum AssetStatus {
    DISPONIBLE("Disponible"),
    ASIGNADO("Asignado"),
    EN_MANTENIMIENTO("En Mantenimiento"),
    BAJA("Baja");

    private final String label;

    AssetStatus(String label) {
        this.label = label;
    }

    /**
     * Obtiene la etiqueta legible del estado.
     *
     * @return etiqueta del estado
     */
    public String getLabel() {
        return label;
    }
}
