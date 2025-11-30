package com.soporti.app.taskmanager.controller;

import com.soporti.app.taskmanager.service.ServicioRepuesto;
import com.soporti.app.taskmanager.service.ServicioTicket;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Controlador para la página de inicio (dashboard).
 */
@Controller
public class ControladorInicio {
    
    private final ServicioTicket servicioTicket;
    private final ServicioRepuesto servicioRepuesto;
    
    public ControladorInicio(ServicioTicket servicioTicket, ServicioRepuesto servicioRepuesto) {
        this.servicioTicket = servicioTicket;
        this.servicioRepuesto = servicioRepuesto;
    }
    
    /**
     * Muestra la página de inicio con indicadores clave y últimos tickets.
     */
    @GetMapping({"/", "/inicio"})
    public String mostrarInicio(Model model) {
        // Métricas básicas
        model.addAttribute("ticketsPendientes", servicioTicket.contarPendientes());
        model.addAttribute("ticketsEnProgreso", servicioTicket.contarEnProgreso());
        model.addAttribute("ticketsCerrados", servicioTicket.contarCerrados());
        model.addAttribute("inventarioBajo", servicioRepuesto.contarStockBajo());
        
        // Métricas de SLA
        model.addAttribute("ticketsEnRiesgo", servicioTicket.contarEnRiesgoSLA());
        model.addAttribute("ticketsVencidos", servicioTicket.contarSLAVencido());
        model.addAttribute("tiempoPromedioResolucion", servicioTicket.calcularTiempoPromedioResolucion());
        
        // Datos para visualización
        model.addAttribute("ultimosTickets", servicioTicket.obtenerUltimos(10));
        
        return "inicio";
    }
    
    /**
     * Muestra la página de ayuda del sistema.
     */
    @GetMapping("/ayuda")
    public String mostrarAyuda() {
        return "ayuda";
    }
}
