package com.softtek.inventory.service;

import com.softtek.inventory.domain.AssetStatus;
import com.softtek.inventory.exception.InvalidStateTransitionException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class AssetStateTransitionValidatorTest {

    private final AssetStateTransitionValidator validator = new AssetStateTransitionValidator();

    @Test
    void permiteTransicionesOperativasValidas() {
        assertDoesNotThrow(() -> validator.validate(AssetStatus.DISPONIBLE, AssetStatus.ASIGNADO));
        assertDoesNotThrow(() -> validator.validate(AssetStatus.ASIGNADO, AssetStatus.EN_MANTENIMIENTO));
        assertDoesNotThrow(() -> validator.validate(AssetStatus.EN_MANTENIMIENTO, AssetStatus.DISPONIBLE));
        assertDoesNotThrow(() -> validator.validate(AssetStatus.DISPONIBLE, AssetStatus.BAJA));
    }

    @Test
    void permiteMismoEstado() {
        assertDoesNotThrow(() -> validator.validate(AssetStatus.ASIGNADO, AssetStatus.ASIGNADO));
    }

    @Test
    void bajaEsEstadoTerminal() {
        assertThrows(InvalidStateTransitionException.class,
                () -> validator.validate(AssetStatus.BAJA, AssetStatus.DISPONIBLE));
        assertThrows(InvalidStateTransitionException.class,
                () -> validator.validate(AssetStatus.BAJA, AssetStatus.ASIGNADO));
        assertThrows(InvalidStateTransitionException.class,
                () -> validator.validate(AssetStatus.BAJA, AssetStatus.EN_MANTENIMIENTO));
    }
}
