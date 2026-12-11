package com.colegio.practicas.model;

public enum Rol {
    ESTUDIANTE("Estudiante"),
    PROFESOR("Profesor supervisor");

    private final String etiqueta;

    Rol(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }
}
