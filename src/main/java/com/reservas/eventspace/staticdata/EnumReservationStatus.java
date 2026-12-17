package com.reservas.eventspace.staticdata;

import java.text.Normalizer;

public enum EnumReservationStatus {
    PENDING("Pendiente"),
	ACCEPTED("Aceptada"),
	CONFIRMED("Confirmada"),
	COMPLETED("Completada"),
	REJECTED("Rechazada"),
	EXPIRED("Expirada"),
	CANCELLED("Cancelada");

    public String value;

    EnumReservationStatus(String value) {
        this.value = value;
    }

    @Override 
    public String toString() {
        return this.value;
    }

    public static EnumReservationStatus fromValue(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        
        String normalized = normalize(value);

        for (EnumReservationStatus status : EnumReservationStatus.values()) {
            if (normalize(status.value).equals(normalized) || normalize(status.name()).equals(normalized)) {
                return status;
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
