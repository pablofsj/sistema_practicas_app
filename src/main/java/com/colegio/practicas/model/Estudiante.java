package com.colegio.practicas.model;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.PrimaryKeyJoinColumn;
import jakarta.persistence.Table;

@Entity
@Table(name = "estudiante")
@DiscriminatorValue("ESTUDIANTE")
@PrimaryKeyJoinColumn(name = "persona_id")
public class Estudiante extends Persona {

    @Column(nullable = false, length = 80)
    private String carrera;

    @Column(name = "anio_egreso")
    private Integer anioEgreso;

    @Column(length = 30)
    private String jornada;

    protected Estudiante() {
        // Requerido por JPA.
    }

    public Estudiante(String rut, String nombreCompleto, String email, String telefono,
                      String passwordHash, String carrera, Integer anioEgreso, String jornada) {
        super(rut, nombreCompleto, email, telefono, passwordHash, Rol.ESTUDIANTE);
        this.carrera = carrera;
        this.anioEgreso = anioEgreso;
        this.jornada = jornada;
    }

    public String getCarrera() {
        return carrera;
    }

    public void setCarrera(String carrera) {
        this.carrera = carrera;
    }

    public Integer getAnioEgreso() {
        return anioEgreso;
    }

    public void setAnioEgreso(Integer anioEgreso) {
        this.anioEgreso = anioEgreso;
    }

    public String getJornada() {
        return jornada;
    }

    public void setJornada(String jornada) {
        this.jornada = jornada;
    }
}
