package com.colegio.practicas.repository;

import com.colegio.practicas.model.EventoAuditoria;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface EventoAuditoriaRepository extends MongoRepository<EventoAuditoria, String> {

    List<EventoAuditoria> findTop6ByOrderByFechaDesc();

    List<EventoAuditoria> findByEntidadAndEntidadIdOrderByFechaDesc(String entidad, String entidadId);

    Page<EventoAuditoria> findAllByOrderByFechaDesc(Pageable pageable);
}
