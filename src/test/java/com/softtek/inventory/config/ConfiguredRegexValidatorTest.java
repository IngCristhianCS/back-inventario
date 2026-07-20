package com.softtek.inventory.config;

import com.softtek.inventory.validation.AssetValidationProperties;
import com.softtek.inventory.validation.ConfiguredPattern;
import com.softtek.inventory.validation.ConfiguredRegexValidator;
import jakarta.validation.ConstraintValidatorContext;
import org.junit.jupiter.api.Test;

import java.lang.annotation.Annotation;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ConfiguredRegexValidatorTest {

    @Test
    void shouldValidateValueAgainstConfiguredPattern() {
        AssetValidationProperties properties = new AssetValidationProperties();
        properties.setPatterns(Map.of("serialNumber", "^[A-Za-z0-9\\-]{2,60}$"));
        properties.setMessages(Map.of("serialNumber", "Formato inválido"));

        ConfiguredRegexValidator validator = new ConfiguredRegexValidator(properties);
        validator.initialize(new ConfiguredPattern() {
            @Override
            public Class<? extends Annotation> annotationType() {
                return ConfiguredPattern.class;
            }

            @Override
            public String field() {
                return "serialNumber";
            }

            @Override
            public String message() {
                return "";
            }

            @Override
            public Class<?>[] groups() {
                return new Class<?>[0];
            }

            @Override
            public Class<? extends jakarta.validation.Payload>[] payload() {
                return new Class[0];
            }
        });

        ConstraintValidatorContext context = mock(ConstraintValidatorContext.class);
        ConstraintValidatorContext.ConstraintViolationBuilder builder = mock(ConstraintValidatorContext.ConstraintViolationBuilder.class);

        when(context.buildConstraintViolationWithTemplate(anyString())).thenReturn(builder);
        when(builder.addConstraintViolation()).thenReturn(context);

        assertTrue(validator.isValid("SN-001", context));
        assertFalse(validator.isValid("SN@001", context));
    }
}
