package com.colegio.practicas.service;

/** Error de negocio esperado: se muestra al usuario sin traza técnica. */
public class ReglaNegocioException extends RuntimeException {

    public ReglaNegocioException(String mensaje) {
        super(mensaje);
    }
}
