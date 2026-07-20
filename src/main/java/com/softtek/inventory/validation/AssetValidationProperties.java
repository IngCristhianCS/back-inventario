package com.softtek.inventory.validation;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Component
@ConfigurationProperties(prefix = "inventory.validation")
/**
 * Propiedades de validación de activos definidas en application.yml.
 * Incluye patrones y mensajes personalizados para los campos validados.
 */
public class AssetValidationProperties {
    private Map<String, String> patterns = new HashMap<>();
    private Map<String, String> messages = new HashMap<>();

    /**
     * Obtiene los patrones de validación configurados.
     *
     * @return mapa de patrones por campo
     */
    public Map<String, String> getPatterns() {
        return patterns;
    }

    /**
     * Establece los patrones de validación configurados.
     *
     * @param patterns mapa de patrones por campo
     */
    public void setPatterns(Map<String, String> patterns) {
        this.patterns = patterns;
    }

    /**
     * Obtiene los mensajes de error configurados.
     *
     * @return mapa de mensajes por campo
     */
    public Map<String, String> getMessages() {
        return messages;
    }

    /**
     * Establece los mensajes de error configurados.
     *
     * @param messages mapa de mensajes por campo
     */
    public void setMessages(Map<String, String> messages) {
        this.messages = messages;
    }
}
