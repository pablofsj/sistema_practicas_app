package com.colegio.practicas.dto;

import com.colegio.practicas.model.Practica;

import java.util.List;

/** Datos agregados del panel principal, calculados según el rol. */
public record ResumenPanel(
        long total,
        long enCurso,
        long finalizadas,
        long registradas,
        long canceladas,
        long horas,
        long estudiantes,
        long empresas,
        int porcentajeEnCurso,
        int porcentajeFinalizadas,
        int porcentajeRegistradas,
        int porcentajeCanceladas,
        List<Practica> recientes,
        List<Practica> proximos
) {
}
