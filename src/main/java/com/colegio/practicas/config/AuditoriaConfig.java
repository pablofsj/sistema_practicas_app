package com.colegio.practicas.config;

import com.colegio.practicas.model.Persona;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.domain.AuditorAware;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Optional;

/** Alimenta los campos creadoPor/actualizadoPor con el usuario autenticado. */
@Configuration
public class AuditoriaConfig {

    @Bean
    public AuditorAware<String> auditorAware() {
        return () -> {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            if (auth != null && auth.isAuthenticated() && auth.getPrincipal() instanceof Persona persona) {
                return Optional.of(persona.getEmail());
            }
            return Optional.of("sistema");
        };
    }
}
