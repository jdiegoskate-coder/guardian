package com.example.guardian;

public enum Rol {
    MOTOCICLISTA("Motociclista"),
    CONDUCTOR_AMBULANCIA("Conductor de Ambulancia");

    private final String etiqueta;

    Rol(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }
}
