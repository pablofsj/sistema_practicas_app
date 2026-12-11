package com.colegio.practicas.dto;

import com.colegio.practicas.model.EstadoPractica;
import com.colegio.practicas.model.Practica;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

/**
 * Datos del formulario de práctica. Las validaciones declarativas protegen la
 * entrada antes de llegar a la capa de servicio.
 */
public class PracticaForm {

    /** Solo lo usa el profesor; el estudiante siempre crea para sí mismo. */
    private Long estudianteId;

    @NotNull(message = "Selecciona una empresa")
    private Long empresaId;

    @NotNull(message = "Selecciona un profesor supervisor")
    private Long profesorId;

    @NotBlank(message = "Ingresa el nombre del jefe directo")
    @Size(max = 120, message = "El nombre no puede superar los 120 caracteres")
    private String jefeNombre;

    @NotBlank(message = "Ingresa el cargo del jefe directo")
    @Size(max = 80, message = "El cargo no puede superar los 80 caracteres")
    private String jefeCargo;

    @NotBlank(message = "Ingresa el correo del jefe directo")
    @Email(message = "El correo del jefe directo no es válido")
    @Size(max = 120, message = "El correo no puede superar los 120 caracteres")
    private String jefeEmail;

    @NotBlank(message = "Ingresa el teléfono del jefe directo")
    @Size(max = 30, message = "El teléfono no puede superar los 30 caracteres")
    private String jefeTelefono;

    @NotNull(message = "Selecciona la fecha de inicio")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate fechaInicio;

    @NotNull(message = "Selecciona la fecha de término")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate fechaTermino;

    @NotBlank(message = "Describe las actividades de la práctica")
    @Size(max = 2000, message = "La descripción no puede superar los 2000 caracteres")
    private String descripcionActividades;

    @NotNull(message = "Indica las horas totales")
    @Min(value = 1, message = "Las horas deben ser al menos 1")
    @Max(value = 2000, message = "Las horas no pueden superar 2000")
    private Integer horasTotales = 240;

    @NotNull(message = "Selecciona el estado de la práctica")
    private EstadoPractica estado = EstadoPractica.REGISTRADA;

    @Size(max = 1000, message = "Las observaciones no pueden superar los 1000 caracteres")
    private String observaciones;

    public static PracticaForm desde(Practica practica) {
        PracticaForm form = new PracticaForm();
        form.estudianteId = practica.getEstudiante().getId();
        form.empresaId = practica.getEmpresa().getId();
        form.profesorId = practica.getProfesorSupervisor().getId();
        form.jefeNombre = practica.getJefeDirecto().getNombre();
        form.jefeCargo = practica.getJefeDirecto().getCargo();
        form.jefeEmail = practica.getJefeDirecto().getEmail();
        form.jefeTelefono = practica.getJefeDirecto().getTelefono();
        form.fechaInicio = practica.getFechaInicio();
        form.fechaTermino = practica.getFechaTermino();
        form.descripcionActividades = practica.getDescripcionActividades();
        form.horasTotales = practica.getHorasTotales();
        form.estado = practica.getEstado();
        form.observaciones = practica.getObservaciones();
        return form;
    }

    public Long getEstudianteId() {
        return estudianteId;
    }

    public void setEstudianteId(Long estudianteId) {
        this.estudianteId = estudianteId;
    }

    public Long getEmpresaId() {
        return empresaId;
    }

    public void setEmpresaId(Long empresaId) {
        this.empresaId = empresaId;
    }

    public Long getProfesorId() {
        return profesorId;
    }

    public void setProfesorId(Long profesorId) {
        this.profesorId = profesorId;
    }

    public String getJefeNombre() {
        return jefeNombre;
    }

    public void setJefeNombre(String jefeNombre) {
        this.jefeNombre = jefeNombre;
    }

    public String getJefeCargo() {
        return jefeCargo;
    }

    public void setJefeCargo(String jefeCargo) {
        this.jefeCargo = jefeCargo;
    }

    public String getJefeEmail() {
        return jefeEmail;
    }

    public void setJefeEmail(String jefeEmail) {
        this.jefeEmail = jefeEmail;
    }

    public String getJefeTelefono() {
        return jefeTelefono;
    }

    public void setJefeTelefono(String jefeTelefono) {
        this.jefeTelefono = jefeTelefono;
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
}
