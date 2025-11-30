package com.soporti.app.taskmanager.controller;

import com.soporti.app.taskmanager.service.ServicioTicket;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * Controlador para la generacion de reportes y metricas.
 */
@Controller
@RequestMapping("/reportes")
@PreAuthorize("hasAnyRole('ADMIN', 'TECNICO')")
public class ControladorReportes {
    
    private final ServicioTicket servicioTicket;
    
    public ControladorReportes(ServicioTicket servicioTicket) {
        this.servicioTicket = servicioTicket;
    }
    
    /**
     * Muestra la pagina principal de reportes con todas las metricas.
     */
    @GetMapping
    public String mostrarReportes(Model model) {
        model.addAttribute("tickets", servicioTicket.obtenerTodos());
        model.addAttribute("seccionActiva", "reportes");
        return "reportes/index";
    }
}
