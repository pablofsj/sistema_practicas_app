package com.colegio.practicas.service;

import com.colegio.practicas.dto.PracticaForm;
import com.colegio.practicas.dto.ResumenPanel;
import com.colegio.practicas.model.AccionAuditoria;
import com.colegio.practicas.model.CambioAuditoria;
import com.colegio.practicas.model.Empresa;
import com.colegio.practicas.model.EstadoPractica;
import com.colegio.practicas.model.Estudiante;
import com.colegio.practicas.model.JefeDirecto;
import com.colegio.practicas.model.Persona;
import com.colegio.practicas.model.Practica;
import com.colegio.practicas.model.Profesor;
import com.colegio.practicas.model.Rol;
import com.colegio.practicas.repository.EmpresaRepository;
import com.colegio.practicas.repository.EstudianteRepository;
import com.colegio.practicas.repository.PracticaRepository;
import com.colegio.practicas.repository.ProfesorRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Lógica de negocio de las prácticas. Aquí se aplican las reglas de acceso por
 * perfil, las validaciones de fechas y el registro de auditoría.
 */
@Service
public class PracticaService {

    private static final String ENTIDAD = "Practica";
    private static final DateTimeFormatter FECHA_AUDITORIA =
            DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final PracticaRepository practicaRepository;
    private final EstudianteRepository estudianteRepository;
    private final ProfesorRepository profesorRepository;
    private final EmpresaRepository empresaRepository;
    private final AuditoriaService auditoriaService;

    public PracticaService(PracticaRepository practicaRepository,
                           EstudianteRepository estudianteRepository,
                           ProfesorRepository profesorRepository,
                           EmpresaRepository empresaRepository,
                           AuditoriaService auditoriaService) {
        this.practicaRepository = practicaRepository;
        this.estudianteRepository = estudianteRepository;
        this.profesorRepository = profesorRepository;
        this.empresaRepository = empresaRepository;
        this.auditoriaService = auditoriaService;
    }

    @Transactional(readOnly = true)
    public List<Practica> listar(Persona actor, String texto, EstadoPractica estado) {
        Long estudianteId = actor.getRol() == Rol.ESTUDIANTE ? actor.getId() : null;
        String filtro = texto == null ? "" : texto.trim();
        return practicaRepository.buscar(estudianteId, estado, filtro);
    }

    @Transactional(readOnly = true)
    public Practica obtener(Persona actor, Long id) {
        Practica practica = practicaRepository.findDetalleById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("La práctica solicitada no existe"));
        verificarAcceso(actor, practica);
        return practica;
    }

    @Transactional
    public Practica crear(Persona actor, PracticaForm form) {
        validar(form);
        Estudiante estudiante = resolverEstudiante(actor, form, null);
        Profesor profesor = resolverProfesor(form.getProfesorId());
        Empresa empresa = resolverEmpresa(form.getEmpresaId());

        Practica practica = new Practica(estudiante, profesor, empresa, jefeDesde(form),
                form.getFechaInicio(), form.getFechaTermino(), form.getDescripcionActividades().trim(),
                form.getHorasTotales(), form.getEstado());
        practica.setObservaciones(limpiar(form.getObservaciones()));

        Practica guardada = practicaRepository.save(practica);
        String resumen = actor.getRol() == Rol.ESTUDIANTE
                ? "Registró su práctica en " + empresa.getNombre()
                : "Registró la práctica de " + estudiante.getNombreCompleto() + " en " + empresa.getNombre();
        auditoriaService.registrar(AccionAuditoria.CREAR, ENTIDAD, guardada.getId(), resumen, List.of());
        return guardada;
    }

    @Transactional
    public Practica actualizar(Persona actor, Long id, PracticaForm form) {
        Practica practica = obtener(actor, id);
        validar(form);

        Estudiante estudiante = resolverEstudiante(actor, form, practica.getEstudiante());
        Profesor profesor = resolverProfesor(form.getProfesorId());
        Empresa empresa = resolverEmpresa(form.getEmpresaId());
        List<CambioAuditoria> cambios = comparar(practica, estudiante, profesor, empresa, form);

        practica.setEstudiante(estudiante);
        practica.setProfesorSupervisor(profesor);
        practica.setEmpresa(empresa);
        practica.setJefeDirecto(jefeDesde(form));
        practica.setFechaInicio(form.getFechaInicio());
        practica.setFechaTermino(form.getFechaTermino());
        practica.setDescripcionActividades(form.getDescripcionActividades().trim());
        practica.setHorasTotales(form.getHorasTotales());
        practica.setEstado(form.getEstado());
        practica.setObservaciones(limpiar(form.getObservaciones()));

        auditoriaService.registrar(AccionAuditoria.ACTUALIZAR, ENTIDAD, practica.getId(),
                "Actualizó la práctica de " + estudiante.getNombreCompleto()
                        + " en " + empresa.getNombre(), cambios);
        return practica;
    }

    @Transactional
    public void eliminar(Persona actor, Long id) {
        Practica practica = obtener(actor, id);
        String resumen = "Eliminó la práctica de " + practica.getEstudiante().getNombreCompleto()
                + " en " + practica.getEmpresa().getNombre();
        practicaRepository.delete(practica);
        auditoriaService.registrar(AccionAuditoria.ELIMINAR, ENTIDAD, id, resumen, List.of());
    }

    @Transactional(readOnly = true)
    public ResumenPanel resumen(Persona actor) {
        Long estudianteId = actor.getRol() == Rol.ESTUDIANTE ? actor.getId() : null;
        long total = estudianteId == null
                ? practicaRepository.count() : practicaRepository.countByEstudianteId(estudianteId);
        long enCurso = contar(EstadoPractica.EN_CURSO, estudianteId);
        long finalizadas = contar(EstadoPractica.FINALIZADA, estudianteId);
        long registradas = contar(EstadoPractica.REGISTRADA, estudianteId);
        long canceladas = contar(EstadoPractica.CANCELADA, estudianteId);
        long horas = Optional.ofNullable(practicaRepository.sumHoras(estudianteId)).orElse(0L);

        List<Practica> recientes = estudianteId == null
                ? practicaRepository.findTop5ByOrderByActualizadoEnDesc()
                : practicaRepository.findTop5ByEstudianteIdOrderByActualizadoEnDesc(estudianteId);
        List<Practica> proximos = practicaRepository.proximosTerminos(LocalDate.now(),
                EstadoPractica.CANCELADA, estudianteId, PageRequest.of(0, 5));

        return new ResumenPanel(total, enCurso, finalizadas, registradas, canceladas, horas,
                estudianteRepository.countByActivoTrue(), empresaRepository.countByActivaTrue(),
                porcentaje(enCurso, total), porcentaje(finalizadas, total),
                porcentaje(registradas, total), porcentaje(canceladas, total),
                recientes, proximos);
    }

    @Transactional(readOnly = true)
    public List<Estudiante> estudiantesActivos() {
        return estudianteRepository.findByActivoTrueOrderByNombreCompletoAsc();
    }

    @Transactional(readOnly = true)
    public List<Profesor> profesoresActivos() {
        return profesorRepository.findByActivoTrueOrderByNombreCompletoAsc();
    }

    private long contar(EstadoPractica estado, Long estudianteId) {
        return estudianteId == null
                ? practicaRepository.countByEstado(estado)
                : practicaRepository.countByEstadoAndEstudianteId(estado, estudianteId);
    }

    private int porcentaje(long parte, long total) {
        return total == 0 ? 0 : (int) Math.round(parte * 100.0 / total);
    }

    private void verificarAcceso(Persona actor, Practica practica) {
        if (actor.getRol() == Rol.ESTUDIANTE
                && !practica.getEstudiante().getId().equals(actor.getId())) {
            throw new AccessDeniedException("Solo puedes acceder a tus propias prácticas");
        }
    }

    private Estudiante resolverEstudiante(Persona actor, PracticaForm form, Estudiante actual) {
        if (actor.getRol() == Rol.ESTUDIANTE) {
            // El estudiante nunca puede crear o mover una práctica hacia otra persona.
            return estudianteRepository.findById(actor.getId())
                    .orElseThrow(() -> new ReglaNegocioException("Tu cuenta de estudiante no está disponible"));
        }
        Long id = form.getEstudianteId() != null ? form.getEstudianteId()
                : actual != null ? actual.getId() : null;
        if (id == null) {
            throw new ReglaNegocioException("Selecciona el estudiante que realizará la práctica");
        }
        Estudiante estudiante = estudianteRepository.findById(id)
                .orElseThrow(() -> new ReglaNegocioException("El estudiante seleccionado no existe"));
        if (!estudiante.isEnabled()) {
            throw new ReglaNegocioException("El estudiante seleccionado está inactivo");
        }
        return estudiante;
    }

    private Profesor resolverProfesor(Long profesorId) {
        if (profesorId == null) {
            throw new ReglaNegocioException("Selecciona un profesor supervisor");
        }
        Profesor profesor = profesorRepository.findById(profesorId)
                .orElseThrow(() -> new ReglaNegocioException("El profesor supervisor no existe"));
        if (!profesor.isEnabled()) {
            throw new ReglaNegocioException("El profesor supervisor está inactivo");
        }
        return profesor;
    }

    private Empresa resolverEmpresa(Long empresaId) {
        if (empresaId == null) {
            throw new ReglaNegocioException("Selecciona una empresa");
        }
        Empresa empresa = empresaRepository.findById(empresaId)
                .orElseThrow(() -> new ReglaNegocioException("La empresa seleccionada no existe"));
        if (!empresa.isActiva()) {
            throw new ReglaNegocioException("La empresa seleccionada está inactiva");
        }
        return empresa;
    }

    private void validar(PracticaForm form) {
        if (form.getFechaInicio() == null || form.getFechaTermino() == null) {
            throw new ReglaNegocioException("Completa las fechas de inicio y término");
        }
        if (form.getFechaTermino().isBefore(form.getFechaInicio())) {
            throw new ReglaNegocioException("La fecha de término debe ser igual o posterior a la de inicio");
        }
        if (form.getHorasTotales() == null || form.getHorasTotales() < 1) {
            throw new ReglaNegocioException("Las horas totales deben ser mayores que cero");
        }
        if (form.getDescripcionActividades() == null || form.getDescripcionActividades().isBlank()) {
            throw new ReglaNegocioException("Describe las actividades de la práctica");
        }
    }

    private JefeDirecto jefeDesde(PracticaForm form) {
        return new JefeDirecto(limpiar(form.getJefeNombre()), limpiar(form.getJefeCargo()),
                limpiar(form.getJefeEmail()), limpiar(form.getJefeTelefono()));
    }

    private String limpiar(String valor) {
        return valor == null ? null : valor.trim();
    }

    /** Compara los valores actuales con el formulario para la bitácora detallada. */
    private List<CambioAuditoria> comparar(Practica actual, Estudiante estudiante, Profesor profesor,
                                           Empresa empresa, PracticaForm form) {
        List<CambioAuditoria> cambios = new ArrayList<>();
        cambio(cambios, "Estudiante", actual.getEstudiante().getNombreCompleto(), estudiante.getNombreCompleto());
        cambio(cambios, "Empresa", actual.getEmpresa().getNombre(), empresa.getNombre());
        cambio(cambios, "Profesor supervisor", actual.getProfesorSupervisor().getNombreCompleto(),
                profesor.getNombreCompleto());
        cambio(cambios, "Jefe directo", actual.getJefeDirecto().getNombre(), form.getJefeNombre());
        cambio(cambios, "Cargo del jefe", actual.getJefeDirecto().getCargo(), form.getJefeCargo());
        cambio(cambios, "Correo del jefe", actual.getJefeDirecto().getEmail(), form.getJefeEmail());
        cambio(cambios, "Teléfono del jefe", actual.getJefeDirecto().getTelefono(), form.getJefeTelefono());
        cambio(cambios, "Fecha de inicio", actual.getFechaInicio(), form.getFechaInicio());
        cambio(cambios, "Fecha de término", actual.getFechaTermino(), form.getFechaTermino());
        cambio(cambios, "Horas totales", actual.getHorasTotales(), form.getHorasTotales());
        cambio(cambios, "Estado", actual.getEstado().getEtiqueta(), form.getEstado().getEtiqueta());
        cambio(cambios, "Actividades", actual.getDescripcionActividades(), form.getDescripcionActividades());
        cambio(cambios, "Observaciones", actual.getObservaciones(), form.getObservaciones());
        return cambios;
    }

    private void cambio(List<CambioAuditoria> cambios, String campo, Object antes, Object despues) {
        String valorAntes = texto(antes);
        String valorDespues = texto(despues);
        if (!valorAntes.equals(valorDespues)) {
            cambios.add(new CambioAuditoria(campo, valorAntes, valorDespues));
        }
    }

    private String texto(Object valor) {
        if (valor == null) {
            return "—";
        }
        if (valor instanceof LocalDate fecha) {
            return fecha.format(FECHA_AUDITORIA);
        }
        String texto = String.valueOf(valor).trim();
        return texto.isEmpty() ? "—" : texto;
    }
}
