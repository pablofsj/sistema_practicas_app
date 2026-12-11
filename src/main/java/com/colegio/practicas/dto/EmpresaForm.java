package com.colegio.practicas.dto;

import com.colegio.practicas.model.Empresa;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class EmpresaForm {

    @NotBlank(message = "Ingresa el nombre de la empresa")
    @Size(max = 140, message = "El nombre no puede superar los 140 caracteres")
    private String nombre;

    @Size(max = 15, message = "El RUT no puede superar los 15 caracteres")
    private String rut;

    @NotBlank(message = "Ingresa la dirección")
    @Size(max = 180, message = "La dirección no puede superar los 180 caracteres")
    private String direccion;

    @Size(max = 30, message = "El teléfono no puede superar los 30 caracteres")
    private String telefono;

    @Email(message = "El correo de la empresa no es válido")
    @Size(max = 120, message = "El correo no puede superar los 120 caracteres")
    private String email;

    @Size(max = 80, message = "El rubro no puede superar los 80 caracteres")
    private String rubro;

    @Size(max = 80, message = "La ciudad no puede superar los 80 caracteres")
    private String ciudad;

    private boolean activa = true;

    public static EmpresaForm desde(Empresa empresa) {
        EmpresaForm form = new EmpresaForm();
        form.nombre = empresa.getNombre();
        form.rut = empresa.getRut();
        form.direccion = empresa.getDireccion();
        form.telefono = empresa.getTelefono();
        form.email = empresa.getEmail();
        form.rubro = empresa.getRubro();
        form.ciudad = empresa.getCiudad();
        form.activa = empresa.isActiva();
        return form;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getRut() {
        return rut;
    }

    public void setRut(String rut) {
        this.rut = rut;
    }

    public String getDireccion() {
        return direccion;
    }

    public void setDireccion(String direccion) {
        this.direccion = direccion;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getRubro() {
        return rubro;
    }

    public void setRubro(String rubro) {
        this.rubro = rubro;
    }

    public String getCiudad() {
        return ciudad;
    }

    public void setCiudad(String ciudad) {
        this.ciudad = ciudad;
    }

    public boolean isActiva() {
        return activa;
    }

    public void setActiva(boolean activa) {
        this.activa = activa;
    }
}
