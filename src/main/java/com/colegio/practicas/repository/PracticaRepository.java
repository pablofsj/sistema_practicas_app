package com.colegio.practicas.repository;

import com.colegio.practicas.model.EstadoPractica;
import com.colegio.practicas.model.Practica;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface PracticaRepository extends JpaRepository<Practica, Long> {

    /**
     * Búsqueda única para ambos perfiles: el servicio pasa el id del estudiante
     * cuando el usuario es estudiante, o {@code null} cuando es profesor.
     */
    @EntityGraph(attributePaths = {"estudiante", "profesorSupervisor", "empresa"})
    @Query("""
            select p from Practica p
            join p.estudiante e
            join p.empresa em
            join p.profesorSupervisor pr
            where (:estudianteId is null or e.id = :estudianteId)
              and (:estado is null or p.estado = :estado)
              and (:texto = ''
                   or lower(e.nombreCompleto) like lower(concat('%', :texto, '%'))
                   or lower(em.nombre) like lower(concat('%', :texto, '%'))
                   or lower(pr.nombreCompleto) like lower(concat('%', :texto, '%')))
            order by p.fechaInicio desc, p.id desc
            """)
    List<Practica> buscar(@Param("estudianteId") Long estudianteId,
                          @Param("estado") EstadoPractica estado,
                          @Param("texto") String texto);

    @EntityGraph(attributePaths = {"estudiante", "profesorSupervisor", "empresa"})
    Optional<Practica> findDetalleById(Long id);

    @EntityGraph(attributePaths = {"estudiante", "profesorSupervisor", "empresa"})
    List<Practica> findTop5ByOrderByActualizadoEnDesc();

    @EntityGraph(attributePaths = {"estudiante", "profesorSupervisor", "empresa"})
    List<Practica> findTop5ByEstudianteIdOrderByActualizadoEnDesc(Long estudianteId);

    @EntityGraph(attributePaths = {"estudiante", "profesorSupervisor", "empresa"})
    @Query("""
            select p from Practica p
            where p.estado <> :cancelada
              and p.fechaTermino >= :hoy
              and (:estudianteId is null or p.estudiante.id = :estudianteId)
            order by p.fechaTermino asc, p.id asc
            """)
    List<Practica> proximosTerminos(@Param("hoy") LocalDate hoy,
                                    @Param("cancelada") EstadoPractica cancelada,
                                    @Param("estudianteId") Long estudianteId,
                                    Pageable pageable);

    long countByEstado(EstadoPractica estado);

    long countByEstadoAndEstudianteId(EstadoPractica estado, Long estudianteId);

    long countByEstudianteId(Long estudianteId);

    long countByEmpresaId(Long empresaId);

    boolean existsByEmpresaId(Long empresaId);

    @Query("select coalesce(sum(p.horasTotales), 0) from Practica p "
            + "where (:estudianteId is null or p.estudiante.id = :estudianteId)")
    Long sumHoras(@Param("estudianteId") Long estudianteId);
}
