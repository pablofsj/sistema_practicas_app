package com.colegio.practicas.service;

/** Recurso inexistente; el manejador global lo traduce a HTTP 404. */
public class RecursoNoEncontradoException extends RuntimeException {

    public RecursoNoEncontradoException(String mensaje) {
        super(mensaje);
    }
}
