package com.colegio.practicas.model;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.PrimaryKeyJoinColumn;
import jakarta.persistence.Table;

@Entity
@Table(name = "profesor")
@DiscriminatorValue("PROFESOR")
@PrimaryKeyJoinColumn(name = "persona_id")
public class Profesor extends Persona {

    @Column(nullable = false, length = 80)
    private String departamento;

    @Column(length = 80)
    private String especialidad;

    @Column(length = 40)
    private String oficina;

    @Column(length = 20)
    private String anexo;

    protected Profesor() {
        // Requerido por JPA.
    }

    public Profesor(String rut, String nombreCompleto, String email, String telefono,
                    String passwordHash, String departamento, String especialidad,
                    String oficina, String anexo) {
        super(rut, nombreCompleto, email, telefono, passwordHash, Rol.PROFESOR);
        this.departamento = departamento;
        this.especialidad = especialidad;
        this.oficina = oficina;
        this.anexo = anexo;
    }

    public String getDepartamento() {
        return departamento;
    }

    public void setDepartamento(String departamento) {
        this.departamento = departamento;
    }

    public String getEspecialidad() {
        return especialidad;
    }

    public void setEspecialidad(String especialidad) {
        this.especialidad = especialidad;
    }

    public String getOficina() {
        return oficina;
    }

    public void setOficina(String oficina) {
        this.oficina = oficina;
    }

    public String getAnexo() {
        return anexo;
    }

    public void setAnexo(String anexo) {
        this.anexo = anexo;
    }
}
