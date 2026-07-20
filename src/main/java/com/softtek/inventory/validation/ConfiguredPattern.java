package com.softtek.inventory.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.Documented;
import java.lang.annotation.Retention;
import java.lang.annotation.Target;

import static java.lang.annotation.ElementType.FIELD;
import static java.lang.annotation.RetentionPolicy.RUNTIME;

/**
 * Anotación personalizada para validar campos de entidades usando patrones configurados en `application.yml`.
 * Permite especificar el nombre del campo a validar y utiliza un validador que obtiene el patrón correspondiente.
 */
@Documented
@Constraint(validatedBy = ConfiguredRegexValidator.class)
@Target({FIELD})
@Retention(RUNTIME)
public @interface ConfiguredPattern {
    String field();
    String message() default "Valor inválido";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}
