package com.colegio.practicas.model;

import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import org.hibernate.envers.Audited;
import org.hibernate.envers.RelationTargetAuditMode;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * Registro central del sistema: une al estudiante, la empresa, el jefe directo
 * y el profesor supervisor, con fechas, actividades y estado.
 */
@Entity
@Table(name = "practica", indexes = {
        @Index(name = "idx_practica_estudiante", columnList = "estudiante_id"),
        @Index(name = "idx_practica_profesor", columnList = "profesor_id"),
        @Index(name = "idx_practica_empresa", columnList = "empresa_id"),
        @Index(name = "idx_practica_estado", columnList = "estado")
})
@Audited
public class Practica extends Auditable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "estudiante_id", nullable = false)
    @Audited(targetAuditMode = RelationTargetAuditMode.NOT_AUDITED)
    private Estudiante estudiante;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "profesor_id", nullable = false)
    @Audited(targetAuditMode = RelationTargetAuditMode.NOT_AUDITED)
    private Profesor profesorSupervisor;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "empresa_id", nullable = false)
    private Empresa empresa;

    @Embedded
    private JefeDirecto jefeDirecto = new JefeDirecto();

    @Column(name = "fecha_inicio", nullable = false)
    private LocalDate fechaInicio;

    @Column(name = "fecha_termino", nullable = false)
    private LocalDate fechaTermino;

    @Column(name = "descripcion_actividades", nullable = false, length = 2000)
    private String descripcionActividades;

    @Column(name = "horas_totales", nullable = false)
    private Integer horasTotales;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EstadoPractica estado;

    @Column(length = 1000)
    private String observaciones;

    protected Practica() {
        // Requerido por JPA.
    }

    public Practica(Estudiante estudiante, Profesor profesorSupervisor, Empresa empresa,
                    JefeDirecto jefeDirecto, LocalDate fechaInicio, LocalDate fechaTermino,
                    String descripcionActividades, Integer horasTotales, EstadoPractica estado) {
        this.estudiante = estudiante;
        this.profesorSupervisor = profesorSupervisor;
        this.empresa = empresa;
        this.jefeDirecto = jefeDirecto;
        this.fechaInicio = fechaInicio;
        this.fechaTermino = fechaTermino;
        this.descripcionActividades = descripcionActividades;
        this.horasTotales = horasTotales;
        this.estado = estado;
    }

    public Long getId() {
        return id;
    }

    public Estudiante getEstudiante() {
        return estudiante;
    }

    public void setEstudiante(Estudiante estudiante) {
        this.estudiante = estudiante;
    }

    public Profesor getProfesorSupervisor() {
        return profesorSupervisor;
    }

    public void setProfesorSupervisor(Profesor profesorSupervisor) {
        this.profesorSupervisor = profesorSupervisor;
    }

    public Empresa getEmpresa() {
        return empresa;
    }

    public void setEmpresa(Empresa empresa) {
        this.empresa = empresa;
    }

    public JefeDirecto getJefeDirecto() {
        return jefeDirecto;
    }

    public void setJefeDirecto(JefeDirecto jefeDirecto) {
        this.jefeDirecto = jefeDirecto;
    }

    public LocalDate getFechaInicio() {
        return fechaInicio;
    }

    public void setFechaInicio(LocalDate fechaInicio) {
        this.fechaInicio = fechaInicio;
    }

    public LocalDate getFechaTermino() {
        return fechaTermino;
    }

    public void setFechaTermino(LocalDate fechaTermino) {
        this.fechaTermino = fechaTermino;
    }

    public String getDescripcionActividades() {
        return descripcionActividades;
    }

    public void setDescripcionActividades(String descripcionActividades) {
        this.descripcionActividades = descripcionActividades;
    }

    public Integer getHorasTotales() {
        return horasTotales;
    }

    public void setHorasTotales(Integer horasTotales) {
        this.horasTotales = horasTotales;
    }

    public EstadoPractica getEstado() {
        return estado;
    }

    public void setEstado(EstadoPractica estado) {
        this.estado = estado;
    }

    public String getObservaciones() {
        return observaciones;
    }

    public void setObservaciones(String observaciones) {
        this.observaciones = observaciones;
    }

    /** Porcentaje de avance según las fechas, acotado entre 0 y 100. */
    public int getProgreso() {
        if (fechaInicio == null || fechaTermino == null) {
            return 0;
        }
        long total = ChronoUnit.DAYS.between(fechaInicio, fechaTermino);
        if (total <= 0) {
            return 100;
        }
        long transcurridos = ChronoUnit.DAYS.between(fechaInicio, LocalDate.now());
        return (int) Math.max(0, Math.min(100, Math.round(transcurridos * 100.0 / total)));
    }

    public long getDiasRestantes() {
        if (fechaTermino == null) {
            return 0;
        }
        return Math.max(0, ChronoUnit.DAYS.between(LocalDate.now(), fechaTermino));
    }
}
