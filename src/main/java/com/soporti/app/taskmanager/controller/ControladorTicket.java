package com.soporti.app.taskmanager.controller;

import com.soporti.app.taskmanager.model.Ticket;
import com.soporti.app.taskmanager.model.Transicion;
import com.soporti.app.taskmanager.service.ServicioTicket;
import com.soporti.app.taskmanager.service.ServicioWorkflow;
import com.soporti.app.taskmanager.service.ServicioTecnico;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.HashMap;
import java.util.Map;

/**
 * Controlador para la gestión de tickets de soporte.
 */
@Controller
@RequestMapping("/tickets")
public class ControladorTicket {
    
    private final ServicioTicket servicioTicket;
    private final ServicioWorkflow servicioWorkflow;
    private final ServicioTecnico servicioTecnico;
    
    public ControladorTicket(ServicioTicket servicioTicket, ServicioWorkflow servicioWorkflow, ServicioTecnico servicioTecnico) {
        this.servicioTicket = servicioTicket;
        this.servicioWorkflow = servicioWorkflow;
        this.servicioTecnico = servicioTecnico;
    }
    
    /**
     * Muestra la lista completa de tickets.
     */
    @GetMapping
    public String listarTickets(Model model) {
        model.addAttribute("tickets", servicioTicket.obtenerTodos());
        return "tickets/listado";
    }
    
    /**
     * Muestra el detalle de un ticket específico.
     */
    @GetMapping("/{id}")
    public String verTicket(@PathVariable String id, Model model) {
        return servicioTicket.obtenerPorId(id)
                .map(ticket -> {
                    model.addAttribute("ticket", ticket);
                    model.addAttribute("transicionesPosibles", 
                        servicioWorkflow.obtenerTransicionesPosibles(ticket.getEstado()));
                    return "tickets/detalle";
                })
                .orElse("redirect:/tickets");
    }
    
    /**
     * Muestra el tablero Kanban de tickets.
     */
    @GetMapping("/kanban")
    public String mostrarKanban(Model model) {
        model.addAttribute("ticketsPorEstado", servicioWorkflow.obtenerTicketsPorEstado());
        model.addAttribute("estados", servicioWorkflow.obtenerEstados());
        model.addAttribute("tecnicos", servicioTecnico.listarActivos());
        return "tickets/kanban";
    }
    
    /**
     * API para cambiar el estado de un ticket.
     */
    @PostMapping("/transicion")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> cambiarEstado(@RequestBody Transicion transicion) {
        Map<String, Object> respuesta = new HashMap<>();
        
        if (transicion == null || !transicion.esValida()) {
            respuesta.put("exito", false);
            respuesta.put("mensaje", "Datos de transición inválidos");
            return ResponseEntity.badRequest().body(respuesta);
        }
        
        boolean exitoso = servicioWorkflow.ejecutarTransicion(transicion);
        
        if (exitoso) {
            respuesta.put("exito", true);
            respuesta.put("mensaje", "Estado actualizado exitosamente");
            return ResponseEntity.ok(respuesta);
        } else {
            respuesta.put("exito", false);
            respuesta.put("mensaje", "No se pudo realizar la transición");
            return ResponseEntity.badRequest().body(respuesta);
        }
    }
    
    /**
     * Muestra el formulario para crear un nuevo ticket.
     */
    @GetMapping("/crear")
    public String mostrarFormularioCrear(Model model) {
        model.addAttribute("ticket", new Ticket());
        model.addAttribute("estados", servicioWorkflow.obtenerEstados());
        model.addAttribute("tecnicos", servicioTecnico.listarActivos());
        return "tickets/crear";
    }
    
    /**
     * Procesa la creación de un nuevo ticket.
     */
    @PostMapping("/crear")
    public String crearTicket(@ModelAttribute Ticket ticket, RedirectAttributes redirectAttributes) {
        try {
            servicioTicket.crear(ticket);
            redirectAttributes.addFlashAttribute("mensaje", "Ticket creado exitosamente");
            redirectAttributes.addFlashAttribute("tipoMensaje", "success");
            return "redirect:/tickets/" + ticket.getId();
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("mensaje", "Error al crear el ticket: " + e.getMessage());
            redirectAttributes.addFlashAttribute("tipoMensaje", "danger");
            return "redirect:/tickets/crear";
        }
    }
    
    /**
     * Muestra el formulario para editar un ticket existente.
     */
    @GetMapping("/{id}/editar")
    public String mostrarFormularioEditar(@PathVariable String id, Model model, RedirectAttributes redirectAttributes) {
        return servicioTicket.obtenerPorId(id)
                .map(ticket -> {
                    model.addAttribute("ticket", ticket);
                    model.addAttribute("estados", servicioWorkflow.obtenerEstados());
                    model.addAttribute("tecnicos", servicioTecnico.listarActivos());
                    return "tickets/editar";
                })
                .orElseGet(() -> {
                    redirectAttributes.addFlashAttribute("mensaje", "Ticket no encontrado");
                    redirectAttributes.addFlashAttribute("tipoMensaje", "warning");
                    return "redirect:/tickets";
                });
    }
    
    /**
     * Procesa la actualización de un ticket.
     */
    @PostMapping("/{id}/editar")
    public String actualizarTicket(@PathVariable String id, @ModelAttribute Ticket ticket, 
                                   RedirectAttributes redirectAttributes) {
        try {
            ticket.setId(id);
            servicioTicket.actualizarTicket(ticket);
            redirectAttributes.addFlashAttribute("mensaje", "Ticket actualizado exitosamente");
            redirectAttributes.addFlashAttribute("tipoMensaje", "success");
            return "redirect:/tickets/" + id;
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("mensaje", "Error al actualizar el ticket: " + e.getMessage());
            redirectAttributes.addFlashAttribute("tipoMensaje", "danger");
            return "redirect:/tickets/" + id + "/editar";
        }
    }
    
    /**
     * Elimina un ticket.
     */
    @PostMapping("/{id}/eliminar")
    public String eliminarTicket(@PathVariable String id, RedirectAttributes redirectAttributes) {
        try {
            boolean eliminado = servicioTicket.eliminar(id);
            if (eliminado) {
                redirectAttributes.addFlashAttribute("mensaje", "Ticket eliminado exitosamente");
                redirectAttributes.addFlashAttribute("tipoMensaje", "success");
            } else {
                redirectAttributes.addFlashAttribute("mensaje", "No se pudo eliminar el ticket");
                redirectAttributes.addFlashAttribute("tipoMensaje", "warning");
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("mensaje", "Error al eliminar el ticket: " + e.getMessage());
            redirectAttributes.addFlashAttribute("tipoMensaje", "danger");
        }
        return "redirect:/tickets";
    }
}
