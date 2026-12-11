package com.colegio.practicas.service;

import com.colegio.practicas.dto.PracticaForm;
import com.colegio.practicas.model.Empresa;
import com.colegio.practicas.model.EstadoPractica;
import com.colegio.practicas.model.Estudiante;
import com.colegio.practicas.model.Practica;
import com.colegio.practicas.model.Profesor;
import com.colegio.practicas.repository.EmpresaRepository;
import com.colegio.practicas.repository.EstudianteRepository;
import com.colegio.practicas.repository.PracticaRepository;
import com.colegio.practicas.repository.ProfesorRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class PracticaServiceTest {

    private static final AtomicInteger SECUENCIA = new AtomicInteger(1);

    @Autowired
    private PracticaService practicaService;

    @Autowired
    private EstudianteRepository estudianteRepository;

    @Autowired
    private ProfesorRepository profesorRepository;

    @Autowired
    private EmpresaRepository empresaRepository;

    @Autowired
    private PracticaRepository practicaRepository;

    @Test
    void unEstudianteSoloVeYSusPropiosRegistros() {
        Estudiante ana = crearEstudiante("Ana");
        Estudiante beto = crearEstudiante("Beto");
        Profesor profesor = crearProfesor();
        Empresa empresa = crearEmpresa();

        Practica deAna = practicaService.crear(ana, formulario(ana, profesor, empresa, EstadoPractica.EN_CURSO));
        Practica deBeto = practicaService.crear(profesor,
                formulario(beto, profesor, empresa, EstadoPractica.REGISTRADA));

        List<Practica> visibles = practicaService.listar(ana, null, null);

        assertThat(visibles).extracting(Practica::getId).containsExactly(deAna.getId());
        assertThatThrownBy(() -> practicaService.obtener(ana, deBeto.getId()))
                .isInstanceOf(AccessDeniedException.class);
    }

    @Test
    void elProfesorPuedeActualizarYEliminarLaPracticaDeCualquierEstudiante() {
        Estudiante estudiante = crearEstudiante("Carla");
        Profesor profesor = crearProfesor();
        Empresa empresa = crearEmpresa();
        Practica practica = practicaService.crear(estudiante,
                formulario(estudiante, profesor, empresa, EstadoPractica.REGISTRADA));

        PracticaForm cambios = formulario(estudiante, profesor, empresa, EstadoPractica.EN_CURSO);
        cambios.setHorasTotales(320);
        cambios.setObservaciones("Actualizada por el profesor supervisor.");

        Practica actualizada = practicaService.actualizar(profesor, practica.getId(), cambios);

        assertThat(actualizada.getEstado()).isEqualTo(EstadoPractica.EN_CURSO);
        assertThat(actualizada.getHorasTotales()).isEqualTo(320);
        assertThat(actualizada.getObservaciones()).contains("profesor");

        practicaService.eliminar(profesor, practica.getId());

        assertThat(practicaRepository.findById(practica.getId())).isEmpty();
    }

    @Test
    void noSePuedeRegistrarUnaFechaDeTerminoAnteriorAlInicio() {
        Estudiante estudiante = crearEstudiante("Damián");
        Profesor profesor = crearProfesor();
        Empresa empresa = crearEmpresa();
        PracticaForm formulario = formulario(estudiante, profesor, empresa, EstadoPractica.REGISTRADA);
        formulario.setFechaInicio(LocalDate.now());
        formulario.setFechaTermino(LocalDate.now().minusDays(1));

        assertThatThrownBy(() -> practicaService.crear(estudiante, formulario))
                .isInstanceOf(ReglaNegocioException.class)
                .hasMessageContaining("término");
    }

    @Test
    void unEstudianteNoPuedeMoverSuPracticaAOtroEstudiante() {
        Estudiante titular = crearEstudiante("Elena");
        Estudiante otra = crearEstudiante("Fabián");
        Profesor profesor = crearProfesor();
        Empresa empresa = crearEmpresa();
        Practica practica = practicaService.crear(titular,
                formulario(titular, profesor, empresa, EstadoPractica.REGISTRADA));

        PracticaForm cambios = formulario(otra, profesor, empresa, EstadoPractica.REGISTRADA);

        practicaService.actualizar(titular, practica.getId(), cambios);

        Practica actualizada = practicaRepository.findById(practica.getId()).orElseThrow();
        assertThat(actualizada.getEstudiante().getId()).isEqualTo(titular.getId());
    }

    @Test
    void elResumenDelEstudianteSoloCuentaSusPracticas() {
        Estudiante estudiante = crearEstudiante("Gabriela");
        Profesor profesor = crearProfesor();
        Empresa empresa = crearEmpresa();
        practicaService.crear(estudiante, formulario(estudiante, profesor, empresa, EstadoPractica.EN_CURSO));
        practicaService.crear(estudiante, formulario(estudiante, profesor, empresa, EstadoPractica.FINALIZADA));
        practicaService.crear(crearEstudiante("Hugo"),
                formulario(null, profesor, empresa, EstadoPractica.EN_CURSO));

        var resumen = practicaService.resumen(estudiante);

        assertThat(resumen.total()).isEqualTo(2);
        assertThat(resumen.enCurso()).isEqualTo(1);
        assertThat(resumen.finalizadas()).isEqualTo(1);
        assertThat(resumen.horas()).isEqualTo(480);
    }

    private Estudiante crearEstudiante(String nombre) {
        int n = SECUENCIA.getAndIncrement();
        return estudianteRepository.save(new Estudiante(
                "90." + n + ".000-1", nombre + " de Prueba", "estudiante" + n + "@test.cl",
                "+56 9 0000 000" + n, "hash", "Técnico en Informática", 2026, "Diurna"));
    }

    private Profesor crearProfesor() {
        int n = SECUENCIA.getAndIncrement();
        return profesorRepository.save(new Profesor(
                "91." + n + ".000-1", "Profesor " + n, "profesor" + n + "@test.cl",
                "+56 9 1000 000" + n, "hash", "Informática", "Prácticas", "B-1", "2000"));
    }

    private Empresa crearEmpresa() {
        int n = SECUENCIA.getAndIncrement();
        return empresaRepository.save(new Empresa(
                "Empresa " + n + " SpA", "92." + n + ".000-1", "Calle " + n,
                "+56 2 2000 000" + n, "empresa" + n + "@test.cl", "Tecnología", "Santiago"));
    }

    private PracticaForm formulario(Estudiante estudiante, Profesor profesor, Empresa empresa,
                                    EstadoPractica estado) {
        PracticaForm form = new PracticaForm();
        form.setEstudianteId(estudiante != null ? estudiante.getId() : null);
        form.setProfesorId(profesor.getId());
        form.setEmpresaId(empresa.getId());
        form.setJefeNombre("Jefe de Prueba");
        form.setJefeCargo("Supervisor");
        form.setJefeEmail("jefe@test.cl");
        form.setJefeTelefono("+56 9 2000 0000");
        form.setFechaInicio(LocalDate.now().minusDays(10));
        form.setFechaTermino(LocalDate.now().plusDays(10));
        form.setDescripcionActividades("Actividades de prueba para la práctica.");
        form.setHorasTotales(240);
        form.setEstado(estado);
        return form;
    }
}
