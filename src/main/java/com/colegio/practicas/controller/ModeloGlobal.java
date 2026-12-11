package com.colegio.practicas.controller;

import com.colegio.practicas.model.Persona;
import com.colegio.practicas.model.Rol;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

/** Datos comunes a todas las vistas: usuario autenticado y su rol. */
@ControllerAdvice
public class ModeloGlobal {

    @ModelAttribute("usuarioActual")
    public Persona usuario(Authentication auth) {
        if (auth != null && auth.isAuthenticated() && auth.getPrincipal() instanceof Persona persona) {
            return persona;
        }
        return null;
    }

    @ModelAttribute("esProfesor")
    public boolean esProfesor(Authentication auth) {
        if (auth != null && auth.isAuthenticated() && auth.getPrincipal() instanceof Persona persona) {
            return persona.getRol() == Rol.PROFESOR;
        }
        return false;
    }
}
