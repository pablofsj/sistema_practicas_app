package com.colegio.practicas.controller;

import com.colegio.practicas.service.AuditoriaService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class AuditoriaController {

    private final AuditoriaService auditoriaService;

    public AuditoriaController(AuditoriaService auditoriaService) {
        this.auditoriaService = auditoriaService;
    }

    @GetMapping("/auditoria")
    public String listar(@RequestParam(defaultValue = "0") int pagina, Model model) {
        var eventos = auditoriaService.listar(pagina);
        model.addAttribute("eventos", eventos);
        model.addAttribute("pagina", pagina);
        model.addAttribute("mongoHabilitado", auditoriaService.estaHabilitada());
        return "auditoria/lista";
    }
}
