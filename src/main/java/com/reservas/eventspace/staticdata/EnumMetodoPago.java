package com.reservas.eventspace.staticdata;

import java.text.Normalizer;

public enum EnumMetodoPago {
    TRANSFERENCIA("Transferencia"),
    EFECTIVO("Efectivo"),
    TARJETA("Tarjeta");

    private final String value;

    EnumMetodoPago(String value) {
        this.value = value;
    }

    public static EnumMetodoPago fromValue(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }

        String normalized = normalize(value);
        for (EnumMetodoPago metodo : values()) {
            if (normalize(metodo.name()).equals(normalized) || normalize(metodo.value).equals(normalized)) {
                return metodo;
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
