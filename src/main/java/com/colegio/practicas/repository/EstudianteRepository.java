package com.colegio.practicas.repository;

import com.colegio.practicas.model.Estudiante;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EstudianteRepository extends JpaRepository<Estudiante, Long> {

    List<Estudiante> findByActivoTrueOrderByNombreCompletoAsc();

    long countByActivoTrue();
}
