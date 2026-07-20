package com.softtek.inventory.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import org.springframework.stereotype.Component;

import java.util.regex.Pattern;

/**
 * Validador que aplica patrones configurados a campos de request.
 */
@Component
public class ConfiguredRegexValidator implements ConstraintValidator<ConfiguredPattern, String> {
    private final AssetValidationProperties properties;
    private String fieldName;
    private String message;

    /**
     * Constructor del validador que usa propiedades de configuración.
     *
     * @param properties propiedades de validación inyectadas
     */
    public ConfiguredRegexValidator(AssetValidationProperties properties) {
        this.properties = properties;
    }
    /**
     * Inicializa el validador con la configuración de la anotación.
     *
     * @param annotation configuración de patrón específico
     */
    @Override
    public void initialize(ConfiguredPattern annotation) {
        this.fieldName = annotation.field();
        this.message = annotation.message();
    }
    /**
     * Valida el valor contra el patrón configurado para el campo.
     *
     * @param value valor a validar
     * @param context contexto de validación de Jakarta
     * @return true si el valor cumple el patrón o es nulo/vacío
     */
    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        if (value == null || value.isBlank()) {
            return true;
        }

        String pattern = properties.getPatterns().get(fieldName);
        if (pattern == null || pattern.isBlank()) {
            return true;
        }

        boolean matches = Pattern.matches(pattern, value);
        if (!matches) {
            context.disableDefaultConstraintViolation();
            String configuredMessage = properties.getMessages().getOrDefault(fieldName, message);
            ConstraintValidatorContext.ConstraintViolationBuilder builder = context.buildConstraintViolationWithTemplate(configuredMessage);
            if (builder != null) {
                builder.addConstraintViolation();
            }
        }
        return matches;
    }
}
