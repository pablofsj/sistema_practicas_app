package com.colegio.practicas.model;

/** Cambio puntual de un campo, guardado dentro de un evento de auditoría. */
public class CambioAuditoria {

    private String campo;
    private String antes;
    private String despues;

    public CambioAuditoria() {
    }

    public CambioAuditoria(String campo, String antes, String despues) {
        this.campo = campo;
        this.antes = antes;
        this.despues = despues;
    }

    public String getCampo() {
        return campo;
    }

    public void setCampo(String campo) {
        this.campo = campo;
    }

    public String getAntes() {
        return antes;
    }

    public void setAntes(String antes) {
        this.antes = antes;
    }

    public String getDespues() {
        return despues;
    }

    public void setDespues(String despues) {
        this.despues = despues;
    }
}
