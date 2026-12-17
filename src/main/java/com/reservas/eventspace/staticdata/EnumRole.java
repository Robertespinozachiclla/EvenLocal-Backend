package com.reservas.eventspace.staticdata;

public enum EnumRole {
    CLIENTE("Cliente", "CLIENTE"),
    PROPIETARIO("Propietario", "PROPIETARIO"),
    ADMINISTRADOR("Administrador", "ADMINISTRADOR");

    private String value;
    private String code;

    EnumRole(String value, String code) {
        this.value = value;
        this.code = code;
    }

    public String getValue() {
        return value;
    }

    public String getCode() {
        return code;
    }

    @Override
    public String toString() {
        return this.name();
    }
    
    public static EnumRole fromValue(String value) {
        for (EnumRole role : EnumRole.values()) {
            if (role.value.equalsIgnoreCase(value) || role.code.equalsIgnoreCase(value)) {
                return role;
            }
        }
        return null;
    }

}
