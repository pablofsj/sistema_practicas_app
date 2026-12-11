package com.colegio.practicas.config;

import com.colegio.practicas.model.AccionAuditoria;
import com.colegio.practicas.model.Empresa;
import com.colegio.practicas.model.EstadoPractica;
import com.colegio.practicas.model.Estudiante;
import com.colegio.practicas.model.JefeDirecto;
import com.colegio.practicas.model.Practica;
import com.colegio.practicas.model.Profesor;
import com.colegio.practicas.repository.EmpresaRepository;
import com.colegio.practicas.repository.EstudianteRepository;
import com.colegio.practicas.repository.PersonaRepository;
import com.colegio.practicas.repository.PracticaRepository;
import com.colegio.practicas.repository.ProfesorRepository;
import com.colegio.practicas.service.AuditoriaService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

/**
 * Datos de demostración. Solo se cargan si la tabla de personas está vacía, de
 * modo que reiniciar la aplicación no duplica registros.
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final PersonaRepository personaRepository;
    private final EstudianteRepository estudianteRepository;
    private final ProfesorRepository profesorRepository;
    private final EmpresaRepository empresaRepository;
    private final PracticaRepository practicaRepository;
    private final AuditoriaService auditoriaService;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(PersonaRepository personaRepository,
                           EstudianteRepository estudianteRepository,
                           ProfesorRepository profesorRepository,
                           EmpresaRepository empresaRepository,
                           PracticaRepository practicaRepository,
                           AuditoriaService auditoriaService,
                           PasswordEncoder passwordEncoder) {
        this.personaRepository = personaRepository;
        this.estudianteRepository = estudianteRepository;
        this.profesorRepository = profesorRepository;
        this.empresaRepository = empresaRepository;
        this.practicaRepository = practicaRepository;
        this.auditoriaService = auditoriaService;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (personaRepository.count() > 0) {
            return;
        }
        log.info("Cargando datos de demostración...");

        Profesor patricia = profesorRepository.save(new Profesor(
                "11.111.111-1", "Patricia Fuentes León", "profesor@colegio.cl", "+56 9 5111 1111",
                passwordEncoder.encode("Profe1234"), "Vinculación con el medio",
                "Supervisión de prácticas", "Dirección Académica", "2100"));
        Profesor ana = profesorRepository.save(new Profesor(
                "12.345.678-9", "Ana Soto Vergara", "ana.soto@colegio.cl", "+56 9 5222 2222",
                passwordEncoder.encode("Profe1234"), "Informática",
                "Desarrollo de software", "B-204", "2204"));
        Profesor carlos = profesorRepository.save(new Profesor(
                "13.456.789-0", "Carlos Muñoz Rivas", "carlos.munoz@colegio.cl", "+56 9 5333 3333",
                passwordEncoder.encode("Profe1234"), "Electricidad",
                "Mantenimiento eléctrico", "C-108", "2310"));

        Estudiante martina = estudianteRepository.save(new Estudiante(
                "20.111.222-3", "Martina Rojas Díaz", "estudiante@colegio.cl", "+56 9 6111 1111",
                passwordEncoder.encode("Estudiante1234"), "Técnico en Informática", 2025, "Diurna"));
        Estudiante benjamin = estudianteRepository.save(new Estudiante(
                "20.222.333-4", "Benjamín Silva Torres", "benjamin.silva@colegio.cl", "+56 9 6222 2222",
                passwordEncoder.encode("Estudiante1234"), "Técnico en Electricidad", 2025, "Diurna"));
        Estudiante fernanda = estudianteRepository.save(new Estudiante(
                "20.333.444-5", "Fernanda López Araya", "fernanda.lopez@colegio.cl", "+56 9 6333 3333",
                passwordEncoder.encode("Estudiante1234"), "Técnico en Administración", 2024, "Vespertina"));
        Estudiante diego = estudianteRepository.save(new Estudiante(
                "20.444.555-6", "Diego Herrera Pérez", "diego.herrera@colegio.cl", "+56 9 6444 4444",
                passwordEncoder.encode("Estudiante1234"), "Técnico en Informática", 2025, "Diurna"));

        Empresa technova = empresaRepository.save(new Empresa(
                "TechNova SpA", "76.111.222-3", "Av. Providencia 1234, Of. 502",
                "+56 2 2345 6789", "contacto@technova.cl", "Tecnología", "Santiago"));
        Empresa andes = empresaRepository.save(new Empresa(
                "Grupo Andes Consultores", "76.222.333-4", "Alameda 980, Piso 8",
                "+56 2 2456 7890", "rrhh@grupoandes.cl", "Consultoría", "Santiago"));
        Empresa clinica = empresaRepository.save(new Empresa(
                "Clínica Sur", "76.333.444-5", "Gran Avenida 4500",
                "+56 2 2567 8901", "practicas@clinicasur.cl", "Salud", "La Cisterna"));
        Empresa vertiente = empresaRepository.save(new Empresa(
                "Constructora Vertiente", "76.444.555-6", "Camino El Bosque 220",
                "+56 2 2678 9012", "contacto@vertiente.cl", "Construcción", "Puente Alto"));
        Empresa banco = empresaRepository.save(new Empresa(
                "Banco del Maipo", "76.555.666-7", "Av. Libertador 1500",
                "+56 2 2789 0123", "talento@bancodelmaipo.cl", "Servicios financieros", "Santiago"));

        LocalDate hoy = LocalDate.now();

        registrar(martina, ana, technova,
                new JefeDirecto("Valentina Paredes", "Líder de Desarrollo", "v.paredes@technova.cl",
                        "+56 9 7111 1111"),
                hoy.minusDays(32), hoy.plusDays(28), 240, EstadoPractica.EN_CURSO,
                "Desarrollo de módulos web con Java y Spring Boot. Participación en revisiones de código, "
                        + "pruebas automatizadas y documentación técnica del equipo.",
                "Excelente adaptación al equipo. Se recomienda continuar con el módulo de reportes.");

        registrar(martina, ana, andes,
                new JefeDirecto("Rodrigo Salinas", "Consultor Senior", "r.salinas@grupoandes.cl",
                        "+56 9 7222 2222"),
                hoy.minusDays(150), hoy.minusDays(45), 320, EstadoPractica.FINALIZADA,
                "Levantamiento de requerimientos y apoyo en la implementación de un sistema de gestión "
                        + "documental para clientes del área pública.",
                "Práctica completada con evaluación destacada.");

        registrar(martina, patricia, banco,
                new JefeDirecto("Camila Navarro", "Jefa de Personas", "c.navarro@bancodelmaipo.cl",
                        "+56 9 7333 3333"),
                hoy.plusDays(12), hoy.plusDays(72), 240, EstadoPractica.REGISTRADA,
                "Apoyo en análisis de datos de clientes, elaboración de reportes y automatización de "
                        + "planillas para el equipo de experiencia.",
                "Pendiente entrega de documentación de ingreso.");

        registrar(benjamin, carlos, clinica,
                new JefeDirecto("Mauricio Fuentes", "Jefe de Mantención", "m.fuentes@clinicasur.cl",
                        "+56 9 7444 4444"),
                hoy.minusDays(20), hoy.plusDays(40), 360, EstadoPractica.EN_CURSO,
                "Mantenimiento preventivo de instalaciones eléctricas, lectura de planos y apoyo en "
                        + "protocolos de seguridad del recinto hospitalario.",
                null);

        registrar(benjamin, carlos, vertiente,
                new JefeDirecto("Paola Reyes", "Supervisora de Obra", "p.reyes@vertiente.cl",
                        "+56 9 7555 5555"),
                hoy.minusDays(80), hoy.minusDays(10), 320, EstadoPractica.CANCELADA,
                "Apoyo en supervisión de instalaciones eléctricas de obra menor.",
                "Cancelada por término anticipado del proyecto de obra.");

        registrar(fernanda, patricia, andes,
                new JefeDirecto("Rodrigo Salinas", "Consultor Senior", "r.salinas@grupoandes.cl",
                        "+56 9 7222 2222"),
                hoy.minusDays(140), hoy.minusDays(35), 300, EstadoPractica.FINALIZADA,
                "Gestión de agenda, elaboración de propuestas comerciales y seguimiento de clientes "
                        + "del sector educación.",
                "Evaluación final: 6,8. Muy buen desempeño en comunicación con clientes.");

        registrar(diego, ana, technova,
                new JefeDirecto("Valentina Paredes", "Líder de Desarrollo", "v.paredes@technova.cl",
                        "+56 9 7111 1111"),
                hoy.minusDays(15), hoy.plusDays(45), 240, EstadoPractica.EN_CURSO,
                "Desarrollo de componentes frontend, integración con APIs internas y pruebas de "
                        + "usabilidad con el equipo de producto.",
                null);

        registrar(diego, carlos, vertiente,
                new JefeDirecto("Paola Reyes", "Supervisora de Obra", "p.reyes@vertiente.cl",
                        "+56 9 7555 5555"),
                hoy.minusDays(200), hoy.minusDays(90), 320, EstadoPractica.FINALIZADA,
                "Control de materiales, apoyo en cubicaciones y levantamiento de avance de partidas "
                        + "eléctricas.",
                "Práctica finalizada conforme al plan de trabajo.");

        log.info("Datos demo listos: 3 profesores, 4 estudiantes, 5 empresas y 8 prácticas.");
        log.info("Acceso profesor: profesor@colegio.cl / Profe1234");
        log.info("Acceso estudiante: estudiante@colegio.cl / Estudiante1234");
    }

    private void registrar(Estudiante estudiante, Profesor profesor, Empresa empresa,
                           JefeDirecto jefe, LocalDate inicio, LocalDate termino, int horas,
                           EstadoPractica estado, String actividades, String observaciones) {
        Practica practica = new Practica(estudiante, profesor, empresa, jefe, inicio, termino,
                actividades, horas, estado);
        practica.setObservaciones(observaciones);
        Practica guardada = practicaRepository.save(practica);
        auditoriaService.registrar(AccionAuditoria.CARGA, "Practica", guardada.getId(),
                "Carga inicial: práctica de " + estudiante.getNombreCompleto()
                        + " en " + empresa.getNombre(), null);
    }
}
