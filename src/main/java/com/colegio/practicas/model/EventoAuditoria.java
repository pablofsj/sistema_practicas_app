package com.colegio.practicas.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/**
 * Evento de auditoría guardado en MongoDB. Es un documento flexible y de solo
 * anexado: los datos transaccionales viven en PostgreSQL y aquí queda la
 * bitácora detallada de cada acción.
 */
@Document(collection = "eventos_auditoria")
@CompoundIndex(name = "idx_evento_entidad", def = "{'entidad': 1, 'entidadId': 1, 'fecha': -1}")
public class EventoAuditoria {

    @Id
    private String id;

    private Instant fecha = Instant.now();
    private String usuario;
    private String rol;
    private AccionAuditoria accion;
    private String entidad;
    private String entidadId;
    private String resumen;
    private String ip;
    private List<CambioAuditoria> cambios = new ArrayList<>();

    public EventoAuditoria() {
    }

    public EventoAuditoria(String usuario, String rol, AccionAuditoria accion, String entidad,
                           String entidadId, String resumen, String ip,
                           List<CambioAuditoria> cambios) {
        this.fecha = Instant.now();
        this.usuario = usuario;
        this.rol = rol;
        this.accion = accion;
        this.entidad = entidad;
        this.entidadId = entidadId;
        this.resumen = resumen;
        this.ip = ip;
        this.cambios = cambios != null ? cambios : new ArrayList<>();
    }

    public String getId() {
        return id;
    }

    public Instant getFecha() {
        return fecha;
    }

    public String getUsuario() {
        return usuario;
    }

    public String getRol() {
        return rol;
    }

    public AccionAuditoria getAccion() {
        return accion;
    }

    public String getEntidad() {
        return entidad;
    }

    public String getEntidadId() {
        return entidadId;
    }

    public String getResumen() {
        return resumen;
    }

    public String getIp() {
        return ip;
    }

    public List<CambioAuditoria> getCambios() {
        return cambios;
    }
}
