package com.colegio.practicas.util;

import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/** Helpers de formato usados por las plantillas Thymeleaf. */
@Component("fmt")
public class Formato {

    private static final Locale ES = Locale.forLanguageTag("es-CL");
    private static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("dd MMM yyyy", ES);
    private static final DateTimeFormatter FECHA_CORTA = DateTimeFormatter.ofPattern("dd/MM/yyyy", ES);
    private static final DateTimeFormatter FECHA_HORA = DateTimeFormatter.ofPattern("dd MMM yyyy · HH:mm", ES);
    private static final DateTimeFormatter HORA = DateTimeFormatter.ofPattern("HH:mm", ES);

    public String fecha(LocalDate fecha) {
        return fecha == null ? "—" : fecha.format(FECHA);
    }

    public String fechaCorta(LocalDate fecha) {
        return fecha == null ? "—" : fecha.format(FECHA_CORTA);
    }

    public String fechaHora(Instant fecha) {
        return fecha == null ? "—" : fecha.atZone(ZoneId.systemDefault()).format(FECHA_HORA);
    }

    public String hora(Instant fecha) {
        return fecha == null ? "—" : fecha.atZone(ZoneId.systemDefault()).format(HORA);
    }

    public String iniciales(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            return "?";
        }
        String[] partes = nombre.trim().split("\\s+");
        if (partes.length == 1) {
            return partes[0].substring(0, 1).toUpperCase(ES);
        }
        return (partes[0].substring(0, 1) + partes[partes.length - 1].substring(0, 1))
                .toUpperCase(ES);
    }

    public String recortar(String texto, int maximo) {
        if (texto == null) {
            return "—";
        }
        return texto.length() <= maximo ? texto : texto.substring(0, maximo - 1) + "…";
    }
}
