package com.reservas.eventspace.staticdata;

import java.text.Normalizer;

public enum EnumPoliticaCancelacion {
    FLEXIBLE("Flexible"),
    MODERADA("Moderada"),
    ESTRICTA("Estricta");

    private final String value;

    EnumPoliticaCancelacion(String value) {
        this.value = value;
    }

    public static EnumPoliticaCancelacion fromValue(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }

        String normalized = normalize(value);
        for (EnumPoliticaCancelacion politica : values()) {
            if (normalize(politica.name()).equals(normalized) || normalize(politica.value).equals(normalized)) {
                return politica;
            }
        }
        return null;
    }

    private static String normalize(String value) {
        return Normalizer.normalize(value, Normalizer.Form.NFD)
                .replaceAll("\\p{InCombiningDiacriticalMarks}+", "")
                .trim()
                .toLowerCase();
    }
}
