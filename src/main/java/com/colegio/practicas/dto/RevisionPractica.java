package com.colegio.practicas.dto;

import java.time.Instant;

/** Revisión Envers lista para mostrar en la línea de tiempo. */
public record RevisionPractica(int numero, Instant fecha, String usuario, boolean existia) {
}
