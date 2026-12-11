package com.colegio.practicas.service;

import com.colegio.practicas.dto.EmpresaForm;
import com.colegio.practicas.model.AccionAuditoria;
import com.colegio.practicas.model.CambioAuditoria;
import com.colegio.practicas.model.Empresa;
import com.colegio.practicas.model.Persona;
import com.colegio.practicas.repository.EmpresaRepository;
import com.colegio.practicas.repository.PracticaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

/** CRUD de empresas, exclusivo del perfil profesor. */
@Service
public class EmpresaService {

    private static final String ENTIDAD = "Empresa";

    private final EmpresaRepository empresaRepository;
    private final PracticaRepository practicaRepository;
    private final AuditoriaService auditoriaService;

    public EmpresaService(EmpresaRepository empresaRepository,
                          PracticaRepository practicaRepository,
                          AuditoriaService auditoriaService) {
        this.empresaRepository = empresaRepository;
        this.practicaRepository = practicaRepository;
        this.auditoriaService = auditoriaService;
    }

    @Transactional(readOnly = true)
    public List<Empresa> listarTodas() {
        return empresaRepository.findAllByOrderByNombreAsc();
    }

    @Transactional(readOnly = true)
    public List<Empresa> listarActivas() {
        return empresaRepository.findByActivaTrueOrderByNombreAsc();
    }

    @Transactional(readOnly = true)
    public Empresa obtener(Long id) {
        return empresaRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("La empresa solicitada no existe"));
    }

    @Transactional(readOnly = true)
    public long contarPracticas(Long empresaId) {
        return practicaRepository.countByEmpresaId(empresaId);
    }

    @Transactional
    public Empresa crear(Persona actor, EmpresaForm form) {
        validarUnica(null, form);
        Empresa empresa = new Empresa(limpiar(form.getNombre()), limpiar(form.getRut()),
                limpiar(form.getDireccion()), limpiar(form.getTelefono()), limpiar(form.getEmail()),
                limpiar(form.getRubro()), limpiar(form.getCiudad()));
        empresa.setActiva(form.isActiva());
        Empresa guardada = empresaRepository.save(empresa);
        auditoriaService.registrar(AccionAuditoria.CREAR, ENTIDAD, guardada.getId(),
                "Registró la empresa " + guardada.getNombre(), List.of());
        return guardada;
    }

    @Transactional
    public Empresa actualizar(Persona actor, Long id, EmpresaForm form) {
        Empresa empresa = obtener(id);
        validarUnica(empresa, form);
        List<CambioAuditoria> cambios = new ArrayList<>();
        cambio(cambios, "Nombre", empresa.getNombre(), form.getNombre());
        cambio(cambios, "RUT", empresa.getRut(), form.getRut());
        cambio(cambios, "Dirección", empresa.getDireccion(), form.getDireccion());
        cambio(cambios, "Teléfono", empresa.getTelefono(), form.getTelefono());
        cambio(cambios, "Correo", empresa.getEmail(), form.getEmail());
        cambio(cambios, "Rubro", empresa.getRubro(), form.getRubro());
        cambio(cambios, "Ciudad", empresa.getCiudad(), form.getCiudad());
        cambio(cambios, "Activa", empresa.isActiva(), form.isActiva());

        empresa.setNombre(limpiar(form.getNombre()));
        empresa.setRut(limpiar(form.getRut()));
        empresa.setDireccion(limpiar(form.getDireccion()));
        empresa.setTelefono(limpiar(form.getTelefono()));
        empresa.setEmail(limpiar(form.getEmail()));
        empresa.setRubro(limpiar(form.getRubro()));
        empresa.setCiudad(limpiar(form.getCiudad()));
        empresa.setActiva(form.isActiva());

        auditoriaService.registrar(AccionAuditoria.ACTUALIZAR, ENTIDAD, empresa.getId(),
                "Actualizó la empresa " + empresa.getNombre(), cambios);
        return empresa;
    }

    @Transactional
    public void eliminar(Persona actor, Long id) {
        Empresa empresa = obtener(id);
        if (practicaRepository.existsByEmpresaId(id)) {
            throw new ReglaNegocioException(
                    "No se puede eliminar una empresa con prácticas asociadas. Puedes marcarla como inactiva.");
        }
        empresaRepository.delete(empresa);
        auditoriaService.registrar(AccionAuditoria.ELIMINAR, ENTIDAD, id,
                "Eliminó la empresa " + empresa.getNombre(), List.of());
    }

    private void validarUnica(Empresa actual, EmpresaForm form) {
        String nombre = form.getNombre() == null ? "" : form.getNombre().trim();
        if (empresaRepository.existsByNombreIgnoreCase(nombre)
                && (actual == null || !actual.getNombre().equalsIgnoreCase(nombre))) {
            throw new ReglaNegocioException("Ya existe una empresa con ese nombre");
        }
        String rut = form.getRut() == null ? "" : form.getRut().trim();
        if (!rut.isEmpty() && empresaRepository.existsByRutIgnoreCase(rut)
                && (actual == null || actual.getRut() == null || !actual.getRut().equalsIgnoreCase(rut))) {
            throw new ReglaNegocioException("Ya existe una empresa con ese RUT");
        }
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
        String texto = String.valueOf(valor).trim();
        return texto.isEmpty() ? "—" : texto;
    }

    private String limpiar(String valor) {
        if (valor == null) {
            return null;
        }
        String limpio = valor.trim();
        return limpio.isEmpty() ? null : limpio;
    }
}
