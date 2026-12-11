package com.colegio.practicas.model;

public enum AccionAuditoria {
    CREAR("Creación", "crear"),
    ACTUALIZAR("Actualización", "actualizar"),
    ELIMINAR("Eliminación", "eliminar"),
    CARGA("Carga inicial", "carga");

    private final String etiqueta;
    private final String claseCss;

    AccionAuditoria(String etiqueta, String claseCss) {
        this.etiqueta = etiqueta;
        this.claseCss = claseCss;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    public String getClaseCss() {
        return claseCss;
    }
}
