package com.colegio.practicas.service;

import com.colegio.practicas.dto.RevisionPractica;
import com.colegio.practicas.model.Practica;
import com.colegio.practicas.model.RevisionEntidad;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.hibernate.envers.AuditReader;
import org.hibernate.envers.AuditReaderFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Lee el historial relacional que Hibernate Envers guarda para las prácticas. */
@Service
public class HistorialService {

    @PersistenceContext
    private EntityManager entityManager;

    @Transactional(readOnly = true)
    public List<RevisionPractica> revisiones(Long practicaId) {
        AuditReader reader = AuditReaderFactory.get(entityManager);
        List<Number> revisiones = reader.getRevisions(Practica.class, practicaId);
        List<RevisionPractica> resultado = new ArrayList<>();
        for (Number numero : revisiones) {
            RevisionEntidad info = reader.findRevision(RevisionEntidad.class, numero);
            Practica historica = reader.find(Practica.class, practicaId, numero);
            resultado.add(new RevisionPractica(numero.intValue(), info.getFecha(),
                    info.getUsuario(), historica != null));
        }
        Collections.reverse(resultado);
        return resultado;
    }
}
