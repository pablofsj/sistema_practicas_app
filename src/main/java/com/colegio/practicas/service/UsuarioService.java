package com.colegio.practicas.service;

import com.colegio.practicas.model.Persona;
import com.colegio.practicas.repository.PersonaRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Integra las personas del colegio con Spring Security. La propia entidad
 * {@link Persona} implementa {@link UserDetails}, así que el usuario
 * autenticado conserva su rol y sus datos.
 */
@Service
public class UsuarioService implements UserDetailsService {

    private final PersonaRepository personaRepository;

    public UsuarioService(PersonaRepository personaRepository) {
        this.personaRepository = personaRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        return personaRepository.findByEmailIgnoreCase(username)
                .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado: " + username));
    }
}
