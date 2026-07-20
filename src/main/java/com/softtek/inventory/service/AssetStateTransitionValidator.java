package com.softtek.inventory.service;

import com.softtek.inventory.domain.AssetStatus;
import com.softtek.inventory.exception.InvalidStateTransitionException;
import org.springframework.stereotype.Component;

import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

/**
 * Encapsula las reglas de transicion entre estados de un activo.
 *
 * Regla minima requerida: un activo en estado BAJA no puede regresar a
 * ningun estado operativo. Adicionalmente se define una maquina de estados
 * coherente para el resto de transiciones.
 */
@Component
public class AssetStateTransitionValidator {

    private final Map<AssetStatus, Set<AssetStatus>> allowedTransitions = new EnumMap<>(AssetStatus.class);

    public AssetStateTransitionValidator() {
        allowedTransitions.put(AssetStatus.DISPONIBLE,
                EnumSet.of(AssetStatus.ASIGNADO, AssetStatus.EN_MANTENIMIENTO, AssetStatus.BAJA));
        allowedTransitions.put(AssetStatus.ASIGNADO,
                EnumSet.of(AssetStatus.DISPONIBLE, AssetStatus.EN_MANTENIMIENTO, AssetStatus.BAJA));
        allowedTransitions.put(AssetStatus.EN_MANTENIMIENTO,
                EnumSet.of(AssetStatus.DISPONIBLE, AssetStatus.ASIGNADO, AssetStatus.BAJA));
        // Estado terminal: BAJA no permite ninguna transicion.
        allowedTransitions.put(AssetStatus.BAJA, EnumSet.noneOf(AssetStatus.class));
    }

    /**
     * Valida que la transicion del estado actual al nuevo sea permitida.
     * Cambiar al mismo estado se considera valido (idempotente).
     *
     * @throws InvalidStateTransitionException si la transicion no esta permitida.
     */
    public void validate(AssetStatus current, AssetStatus target) {
        if (current == target) {
            return;
        }
        Set<AssetStatus> allowed = allowedTransitions.getOrDefault(current, EnumSet.noneOf(AssetStatus.class));
        if (!allowed.contains(target)) {
            throw new InvalidStateTransitionException(current, target);
        }
    }
}
