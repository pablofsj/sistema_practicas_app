package com.colegio.practicas.model;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

/**
 * Datos del supervisor directo en la empresa. Se guarda dentro de la práctica
 * porque suele cambiar junto con el registro y no necesita vida propia.
 */
@Embeddable
public class JefeDirecto {

    @Column(name = "jefe_nombre", length = 120)
    private String nombre;

    @Column(name = "jefe_cargo", length = 80)
    private String cargo;

    @Column(name = "jefe_email", length = 120)
    private String email;

    @Column(name = "jefe_telefono", length = 30)
    private String telefono;

    public JefeDirecto() {
    }

    public JefeDirecto(String nombre, String cargo, String email, String telefono) {
        this.nombre = nombre;
        this.cargo = cargo;
        this.email = email;
        this.telefono = telefono;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getCargo() {
        return cargo;
    }

    public void setCargo(String cargo) {
        this.cargo = cargo;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }
}
