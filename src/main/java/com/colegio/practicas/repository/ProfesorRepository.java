package com.colegio.practicas.repository;

import com.colegio.practicas.model.Profesor;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProfesorRepository extends JpaRepository<Profesor, Long> {

    List<Profesor> findByActivoTrueOrderByNombreCompletoAsc();

    long countByActivoTrue();
}
