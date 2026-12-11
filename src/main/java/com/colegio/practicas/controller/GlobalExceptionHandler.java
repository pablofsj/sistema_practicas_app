package com.colegio.practicas.controller;

import com.colegio.practicas.service.RecursoNoEncontradoException;
import com.colegio.practicas.service.ReglaNegocioException;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.servlet.ModelAndView;

import java.util.Map;

/** Traduce excepciones de dominio a páginas de error sin filtrar detalles técnicos. */
@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(RecursoNoEncontradoException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ModelAndView noEncontrado(RecursoNoEncontradoException ex) {
        return new ModelAndView("error/404", Map.of("mensaje", ex.getMessage()), HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(ReglaNegocioException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ModelAndView reglaNegocio(ReglaNegocioException ex) {
        return new ModelAndView("error/negocio", Map.of("mensaje", ex.getMessage()),
                HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(AccessDeniedException.class)
    @ResponseStatus(HttpStatus.FORBIDDEN)
    public ModelAndView accesoDenegado(AccessDeniedException ex) {
        return new ModelAndView("error/403", HttpStatus.FORBIDDEN);
    }
}
