package com.colegio.practicas.controller;

import com.colegio.practicas.dto.PracticaForm;
import com.colegio.practicas.model.EstadoPractica;
import com.colegio.practicas.model.Persona;
import com.colegio.practicas.model.Practica;
import com.colegio.practicas.model.Rol;
import com.colegio.practicas.service.AuditoriaService;
import com.colegio.practicas.service.EmpresaService;
import com.colegio.practicas.service.HistorialService;
import com.colegio.practicas.service.PracticaService;
import com.colegio.practicas.service.ReglaNegocioException;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/practicas")
public class PracticaController {

    private final PracticaService practicaService;
    private final EmpresaService empresaService;
    private final HistorialService historialService;
    private final AuditoriaService auditoriaService;

    public PracticaController(PracticaService practicaService, EmpresaService empresaService,
                              HistorialService historialService, AuditoriaService auditoriaService) {
        this.practicaService = practicaService;
        this.empresaService = empresaService;
        this.historialService = historialService;
        this.auditoriaService = auditoriaService;
    }

    @ModelAttribute("estados")
    public EstadoPractica[] estados() {
        return EstadoPractica.values();
    }

    @GetMapping
    public String listar(@AuthenticationPrincipal Persona usuario,
                         @RequestParam(required = false) String q,
                         @RequestParam(required = false) EstadoPractica estado,
                         Model model) {
        model.addAttribute("practicas", practicaService.listar(usuario, q, estado));
        model.addAttribute("q", q);
        model.addAttribute("estadoSeleccionado", estado);
        return "practicas/lista";
    }

    @GetMapping("/nueva")
    public String nueva(@AuthenticationPrincipal Persona usuario, Model model) {
        PracticaForm form = new PracticaForm();
        if (usuario.getRol() == Rol.ESTUDIANTE) {
            form.setEstudianteId(usuario.getId());
        }
        model.addAttribute("form", form);
        prepararOpciones(usuario, model);
        model.addAttribute("editando", false);
        return "practicas/formulario";
    }

    @PostMapping
    public String crear(@Valid @ModelAttribute("form") PracticaForm form,
                        BindingResult resultado,
                        @AuthenticationPrincipal Persona usuario,
                        Model model,
                        RedirectAttributes flash) {
        if (resultado.hasErrors()) {
            prepararOpciones(usuario, model);
            model.addAttribute("editando", false);
            return "practicas/formulario";
        }
        try {
            Practica practica = practicaService.crear(usuario, form);
            flash.addFlashAttribute("exito", "Práctica registrada correctamente");
            return "redirect:/practicas/" + practica.getId();
        } catch (ReglaNegocioException ex) {
            resultado.reject("negocio", ex.getMessage());
            prepararOpciones(usuario, model);
            model.addAttribute("editando", false);
            return "practicas/formulario";
        }
    }

    @GetMapping("/{id}")
    public String detalle(@PathVariable Long id, @AuthenticationPrincipal Persona usuario, Model model) {
        Practica practica = practicaService.obtener(usuario, id);
        boolean profesor = usuario.getRol() == Rol.PROFESOR;
        model.addAttribute("practica", practica);
        model.addAttribute("puedeEditar", profesor || practica.getEstudiante().getId().equals(usuario.getId()));
        if (profesor) {
            model.addAttribute("revisiones", historialService.revisiones(id));
            model.addAttribute("eventos", auditoriaService.porEntidad("Practica", id));
        }
        return "practicas/detalle";
    }

    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Long id, @AuthenticationPrincipal Persona usuario, Model model) {
        Practica practica = practicaService.obtener(usuario, id);
        model.addAttribute("form", PracticaForm.desde(practica));
        prepararOpciones(usuario, model);
        model.addAttribute("editando", true);
        model.addAttribute("practicaId", id);
        return "practicas/formulario";
    }

    @PostMapping("/{id}")
    public String actualizar(@PathVariable Long id,
                             @Valid @ModelAttribute("form") PracticaForm form,
                             BindingResult resultado,
                             @AuthenticationPrincipal Persona usuario,
                             Model model,
                             RedirectAttributes flash) {
        if (resultado.hasErrors()) {
            prepararOpciones(usuario, model);
            model.addAttribute("editando", true);
            model.addAttribute("practicaId", id);
            return "practicas/formulario";
        }
        try {
            practicaService.actualizar(usuario, id, form);
            flash.addFlashAttribute("exito", "Práctica actualizada correctamente");
            return "redirect:/practicas/" + id;
        } catch (ReglaNegocioException ex) {
            resultado.reject("negocio", ex.getMessage());
            prepararOpciones(usuario, model);
            model.addAttribute("editando", true);
            model.addAttribute("practicaId", id);
            return "practicas/formulario";
        }
    }

    @PostMapping("/{id}/eliminar")
    public String eliminar(@PathVariable Long id, @AuthenticationPrincipal Persona usuario,
                           RedirectAttributes flash) {
        try {
            practicaService.eliminar(usuario, id);
            flash.addFlashAttribute("exito", "Práctica eliminada correctamente");
        } catch (ReglaNegocioException ex) {
            flash.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/practicas";
    }

    private void prepararOpciones(Persona usuario, Model model) {
        model.addAttribute("empresas", empresaService.listarActivas());
        model.addAttribute("profesores", practicaService.profesoresActivos());
        if (usuario.getRol() == Rol.PROFESOR) {
            model.addAttribute("estudiantes", practicaService.estudiantesActivos());
        }
        model.addAttribute("estudianteActual", usuario);
    }
}
