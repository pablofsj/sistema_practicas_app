package com.colegio.practicas.repository;

import com.colegio.practicas.model.Empresa;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EmpresaRepository extends JpaRepository<Empresa, Long> {

    List<Empresa> findAllByOrderByNombreAsc();

    List<Empresa> findByActivaTrueOrderByNombreAsc();

    boolean existsByNombreIgnoreCase(String nombre);

    boolean existsByRutIgnoreCase(String rut);

    long countByActivaTrue();
}
