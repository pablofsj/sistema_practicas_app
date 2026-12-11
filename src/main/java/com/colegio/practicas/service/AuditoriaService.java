package com.colegio.practicas.service;

import com.colegio.practicas.model.AccionAuditoria;
import com.colegio.practicas.model.CambioAuditoria;
import com.colegio.practicas.model.EventoAuditoria;
import com.colegio.practicas.model.Persona;
import com.colegio.practicas.repository.EventoAuditoriaRepository;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.List;

/**
 * Bitácora de auditoría en MongoDB. Los eventos se escriben después del commit
 * de la transacción relacional, para no dejar rastros de operaciones fallidas.
 */
@Service
public class AuditoriaService {

    private static final Logger log = LoggerFactory.getLogger(AuditoriaService.class);
    private static final String SISTEMA = "sistema";

    private final EventoAuditoriaRepository repositorio;
    private final boolean habilitada;

    public AuditoriaService(EventoAuditoriaRepository repositorio,
                            @Value("${app.auditoria.mongodb.habilitada:true}") boolean habilitada) {
        this.repositorio = repositorio;
        this.habilitada = habilitada;
    }

    public void registrar(AccionAuditoria accion, String entidad, Object entidadId,
                          String resumen, List<CambioAuditoria> cambios) {
        if (!habilitada) {
            return;
        }
        EventoAuditoria evento = construir(accion, entidad, entidadId, resumen, cambios);
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    guardar(evento);
                }
            });
        } else {
            guardar(evento);
        }
    }

    public List<EventoAuditoria> ultimos(int limite) {
        if (!habilitada) {
            return List.of();
        }
        try {
            return repositorio.findTop6ByOrderByFechaDesc().stream().limit(limite).toList();
        } catch (RuntimeException ex) {
            logBitacoraNoDisponible(ex);
            return List.of();
        }
    }

    public List<EventoAuditoria> porEntidad(String entidad, Object entidadId) {
        if (!habilitada) {
            return List.of();
        }
        try {
            return repositorio.findByEntidadAndEntidadIdOrderByFechaDesc(entidad, String.valueOf(entidadId));
        } catch (RuntimeException ex) {
            logBitacoraNoDisponible(ex);
            return List.of();
        }
    }

    public Page<EventoAuditoria> listar(int pagina) {
        if (!habilitada) {
            return Page.empty();
        }
        try {
            return repositorio.findAllByOrderByFechaDesc(PageRequest.of(Math.max(0, pagina), 15));
        } catch (RuntimeException ex) {
            logBitacoraNoDisponible(ex);
            return new PageImpl<>(List.of(), PageRequest.of(Math.max(0, pagina), 15), 0);
        }
    }

    public boolean estaHabilitada() {
        return habilitada;
    }

    private EventoAuditoria construir(AccionAuditoria accion, String entidad, Object entidadId,
                                      String resumen, List<CambioAuditoria> cambios) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        Persona persona = autenticado(auth);
        String usuario = persona != null ? persona.getEmail() : SISTEMA;
        String rol = persona != null ? persona.getRol().getEtiqueta() : SISTEMA;
        return new EventoAuditoria(usuario, rol, accion, entidad, String.valueOf(entidadId),
                resumen, ipActual(), cambios);
    }

    private void guardar(EventoAuditoria evento) {
        try {
            repositorio.save(evento);
        } catch (RuntimeException ex) {
            log.warn("No se pudo guardar el evento de auditoría en MongoDB: {}", ex.getMessage());
        }
    }

    private Persona autenticado(Authentication auth) {
        if (auth != null && auth.isAuthenticated() && auth.getPrincipal() instanceof Persona persona) {
            return persona;
        }
        return null;
    }

    private String ipActual() {
        if (RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes attrs) {
            HttpServletRequest request = attrs.getRequest();
            String reenviada = request.getHeader("X-Forwarded-For");
            if (reenviada != null && !reenviada.isBlank()) {
                return reenviada.split(",")[0].trim();
            }
            return request.getRemoteAddr();
        }
        return null;
    }

    private void logBitacoraNoDisponible(RuntimeException ex) {
        log.warn("Bitácora MongoDB no disponible: {}", ex.getMessage());
    }
}
