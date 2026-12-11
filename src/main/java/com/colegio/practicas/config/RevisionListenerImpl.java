package com.colegio.practicas.config;

import com.colegio.practicas.model.Persona;
import com.colegio.practicas.model.RevisionEntidad;
import org.hibernate.envers.RevisionListener;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

/** Envers instancia este listener fuera de Spring; lee el contexto de seguridad. */
public class RevisionListenerImpl implements RevisionListener {

    @Override
    public void newRevision(Object revisionEntity) {
        RevisionEntidad revision = (RevisionEntidad) revisionEntity;
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated() && auth.getPrincipal() instanceof Persona persona) {
            revision.setUsuario(persona.getEmail());
        } else {
            revision.setUsuario("sistema");
        }
    }
}
