package com.reservas.eventspace.staticdata;

import java.text.Normalizer;

public enum EnumTipoReserva {
    POR_HORA("Por hora"),
    POR_DIA("Por día"),
    INMEDIATA("Inmediata"),
    TODOS("Todos");

    private final String value;

    EnumTipoReserva(String value) {
        this.value = value;
    }

    public static EnumTipoReserva fromValue(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }

        String normalized = normalize(value);
        for (EnumTipoReserva tipo : values()) {
            if (normalize(tipo.name()).equals(normalized) || normalize(tipo.value).equals(normalized)) {
                return tipo;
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
