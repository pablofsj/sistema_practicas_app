package com.colegio.practicas.model;

public enum EstadoPractica {
    REGISTRADA("Registrada", "registrada", "Práctica acordada, aún sin iniciar."),
    EN_CURSO("En curso", "en-curso", "El estudiante está realizando la práctica."),
    FINALIZADA("Finalizada", "finalizada", "La práctica terminó y fue cerrada."),
    CANCELADA("Cancelada", "cancelada", "La práctica fue anulada.");

    private final String etiqueta;
    private final String claseCss;
    private final String descripcion;

    EstadoPractica(String etiqueta, String claseCss, String descripcion) {
        this.etiqueta = etiqueta;
        this.claseCss = claseCss;
        this.descripcion = descripcion;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    public String getClaseCss() {
        return claseCss;
    }

    public String getDescripcion() {
        return descripcion;
    }
}
