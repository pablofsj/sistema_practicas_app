package com.colegio.practicas.controller;

import com.colegio.practicas.dto.EmpresaForm;
import com.colegio.practicas.model.Empresa;
import com.colegio.practicas.model.Persona;
import com.colegio.practicas.service.EmpresaService;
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
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/empresas")
public class EmpresaController {

    private final EmpresaService empresaService;

    public EmpresaController(EmpresaService empresaService) {
        this.empresaService = empresaService;
    }

    @GetMapping
    public String listar(Model model) {
        List<Empresa> empresas = empresaService.listarTodas();
        Map<Long, Long> practicasPorEmpresa = new LinkedHashMap<>();
        for (Empresa empresa : empresas) {
            practicasPorEmpresa.put(empresa.getId(), empresaService.contarPracticas(empresa.getId()));
        }
        model.addAttribute("empresas", empresas);
        model.addAttribute("conteos", practicasPorEmpresa);
        return "empresas/lista";
    }

    @GetMapping("/nueva")
    public String nueva(Model model) {
        model.addAttribute("form", new EmpresaForm());
        model.addAttribute("editando", false);
        return "empresas/formulario";
    }

    @PostMapping
    public String crear(@Valid @ModelAttribute("form") EmpresaForm form, BindingResult resultado,
                        @AuthenticationPrincipal Persona usuario, Model model,
                        RedirectAttributes flash) {
        if (resultado.hasErrors()) {
            model.addAttribute("editando", false);
            return "empresas/formulario";
        }
        try {
            empresaService.crear(usuario, form);
            flash.addFlashAttribute("exito", "Empresa registrada correctamente");
            return "redirect:/empresas";
        } catch (ReglaNegocioException ex) {
            resultado.reject("negocio", ex.getMessage());
            model.addAttribute("editando", false);
            return "empresas/formulario";
        }
    }

    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Long id, Model model) {
        model.addAttribute("form", EmpresaForm.desde(empresaService.obtener(id)));
        model.addAttribute("empresaId", id);
        model.addAttribute("editando", true);
        return "empresas/formulario";
    }

    @PostMapping("/{id}")
    public String actualizar(@PathVariable Long id, @Valid @ModelAttribute("form") EmpresaForm form,
                             BindingResult resultado, @AuthenticationPrincipal Persona usuario,
                             Model model, RedirectAttributes flash) {
        if (resultado.hasErrors()) {
            model.addAttribute("empresaId", id);
            model.addAttribute("editando", true);
            return "empresas/formulario";
        }
        try {
            empresaService.actualizar(usuario, id, form);
            flash.addFlashAttribute("exito", "Empresa actualizada correctamente");
            return "redirect:/empresas";
        } catch (ReglaNegocioException ex) {
            resultado.reject("negocio", ex.getMessage());
            model.addAttribute("empresaId", id);
            model.addAttribute("editando", true);
            return "empresas/formulario";
        }
    }

    @PostMapping("/{id}/eliminar")
    public String eliminar(@PathVariable Long id, @AuthenticationPrincipal Persona usuario,
                           RedirectAttributes flash) {
        try {
            empresaService.eliminar(usuario, id);
            flash.addFlashAttribute("exito", "Empresa eliminada correctamente");
        } catch (ReglaNegocioException ex) {
            flash.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/empresas";
    }
}
