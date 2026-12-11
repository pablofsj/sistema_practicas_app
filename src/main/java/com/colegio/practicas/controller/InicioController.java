package com.colegio.practicas.controller;

import com.colegio.practicas.dto.ResumenPanel;
import com.colegio.practicas.model.Persona;
import com.colegio.practicas.service.AuditoriaService;
import com.colegio.practicas.service.EmpresaService;
import com.colegio.practicas.service.PracticaService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.time.LocalDate;

@Controller
public class InicioController {

    private final PracticaService practicaService;
    private final EmpresaService empresaService;
    private final AuditoriaService auditoriaService;

    public InicioController(PracticaService practicaService, EmpresaService empresaService,
                            AuditoriaService auditoriaService) {
        this.practicaService = practicaService;
        this.empresaService = empresaService;
        this.auditoriaService = auditoriaService;
    }

    @GetMapping("/")
    public String inicio(@AuthenticationPrincipal Persona usuario, Model model) {
        ResumenPanel resumen = practicaService.resumen(usuario);
        model.addAttribute("resumen", resumen);
        model.addAttribute("hoy", LocalDate.now());
        model.addAttribute("empresas", empresaService.listarActivas().stream().limit(4).toList());
        model.addAttribute("ultimosEventos", auditoriaService.ultimos(5));
        return "inicio";
    }
}
