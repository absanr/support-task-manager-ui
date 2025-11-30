package com.soporti.app.taskmanager.controller;

import com.soporti.app.taskmanager.model.Ticket;
import com.soporti.app.taskmanager.model.Usuario;
import com.soporti.app.taskmanager.service.ServicioTicket;
import com.soporti.app.taskmanager.service.ServicioUsuario;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

/**
 * Controlador para la vista de tickets del cliente (USER).
 * Permite a los clientes ver el seguimiento de sus equipos en reparación.
 */
@Controller
@RequestMapping("/mis-tickets")
@RequiredArgsConstructor
@PreAuthorize("hasRole('USER')")
public class ControladorMisTickets {
    
    private final ServicioTicket servicioTicket;
    private final ServicioUsuario servicioUsuario;
    
    /**
     * Lista los tickets donde el usuario actual es el cliente.
     */
    @GetMapping
    public String listarMisTickets(Model model) {
        // Obtener usuario actual
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth.getName();
        
        Usuario usuario = servicioUsuario.buscarPorUsername(username)
            .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
        
        // Obtener tickets del cliente
        List<Ticket> tickets = servicioTicket.obtenerPorClienteUsuario(usuario);
        
        // Calcular estadísticas
        long totalTickets = tickets.size();
        long enProceso = tickets.stream()
            .filter(t -> t.getEstado().equals("Asignado") || 
                        t.getEstado().equals("En diagnóstico") || 
                        t.getEstado().equals("En reparación"))
            .count();
        long listos = tickets.stream()
            .filter(t -> t.getEstado().equals("Listo para entrega"))
            .count();
        long entregados = tickets.stream()
            .filter(t -> t.getEstado().equals("Entregado"))
            .count();
        
        model.addAttribute("tickets", tickets);
        model.addAttribute("totalTickets", totalTickets);
        model.addAttribute("enProceso", enProceso);
        model.addAttribute("listos", listos);
        model.addAttribute("entregados", entregados);
        model.addAttribute("seccionActiva", "mis-tickets");
        
        return "mis-tickets/listado";
    }
    
    /**
     * Muestra el seguimiento detallado de un ticket específico.
     */
    @GetMapping("/{id}")
    public String verSeguimiento(@PathVariable String id, Model model) {
        // Obtener usuario actual
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth.getName();
        
        Usuario usuario = servicioUsuario.buscarPorUsername(username)
            .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
        
        // Obtener ticket
        Ticket ticket = servicioTicket.obtenerPorId(id)
            .orElseThrow(() -> new RuntimeException("Ticket no encontrado"));
        
        // Verificar que el ticket pertenezca al usuario (por clienteUsuario o por nombre de cliente)
        boolean esDelUsuario = false;
        
        // Verificar por clienteUsuario
        if (ticket.getClienteUsuario() != null && ticket.getClienteUsuario().getId().equals(usuario.getId())) {
            esDelUsuario = true;
        }
        
        // Verificar por nombre de cliente (compatibilidad con tickets existentes)
        if (!esDelUsuario && ticket.getCliente() != null) {
            // Comparar por nombre completo o username
            if (ticket.getCliente().equalsIgnoreCase(usuario.getNombreCompleto()) ||
                ticket.getCliente().equalsIgnoreCase(usuario.getUsername())) {
                esDelUsuario = true;
            }
        }
        
        if (!esDelUsuario) {
            throw new RuntimeException("No tienes permiso para ver este ticket");
        }
        
        model.addAttribute("ticket", ticket);
        model.addAttribute("historial", ticket.getHistorial());
        model.addAttribute("seccionActiva", "mis-tickets");
        
        return "mis-tickets/seguimiento";
    }
}
