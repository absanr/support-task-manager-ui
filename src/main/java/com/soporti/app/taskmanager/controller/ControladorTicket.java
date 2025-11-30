package com.soporti.app.taskmanager.controller;

import com.soporti.app.taskmanager.model.Ticket;
import com.soporti.app.taskmanager.model.Transicion;
import com.soporti.app.taskmanager.model.Usuario;
import com.soporti.app.taskmanager.service.ServicioTicket;
import com.soporti.app.taskmanager.service.ServicioWorkflow;
import com.soporti.app.taskmanager.service.ServicioTecnico;
import com.soporti.app.taskmanager.service.ServicioUsuario;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.HashMap;
import java.util.List;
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
    private final ServicioUsuario servicioUsuario;
    
    public ControladorTicket(ServicioTicket servicioTicket, ServicioWorkflow servicioWorkflow, 
                             ServicioTecnico servicioTecnico, ServicioUsuario servicioUsuario) {
        this.servicioTicket = servicioTicket;
        this.servicioWorkflow = servicioWorkflow;
        this.servicioTecnico = servicioTecnico;
        this.servicioUsuario = servicioUsuario;
    }
    
    /**
     * Obtiene el usuario actual autenticado.
     */
    private Usuario obtenerUsuarioActual() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return servicioUsuario.buscarPorUsername(auth.getName())
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
    }
    
    /**
     * Verifica si el usuario actual es ADMIN o TECNICO.
     */
    private boolean esAdminOTecnico() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN") || a.getAuthority().equals("ROLE_TECNICO"));
    }
    
    /**
     * Verifica si el usuario puede ver un ticket específico.
     * ADMIN/TECNICO: todos los tickets
     * USER: solo tickets donde él es el clienteUsuario (para tracking)
     */
    private boolean puedeVerTicket(Ticket ticket) {
        if (esAdminOTecnico()) {
            return true;
        }
        Usuario usuarioActual = obtenerUsuarioActual();
        // USER solo puede ver tickets donde él es el cliente
        return ticket.getClienteUsuario() != null && 
               ticket.getClienteUsuario().getId().equals(usuarioActual.getId());
    }
    
    /**
     * Muestra la lista de tickets.
     * ADMIN/TECNICO: todos los tickets
     * USER: solo tickets donde él es el clienteUsuario (para tracking de su equipo)
     */
    @GetMapping
    public String listarTickets(Model model) {
        List<Ticket> tickets;
        
        if (esAdminOTecnico()) {
            tickets = servicioTicket.obtenerTodos();
        } else {
            // USER: solo ve tickets donde él es el cliente (tracking de sus equipos)
            Usuario usuarioActual = obtenerUsuarioActual();
            tickets = servicioTicket.obtenerPorClienteUsuario(usuarioActual.getId());
        }
        
        model.addAttribute("tickets", tickets);
        model.addAttribute("esUsuarioNormal", !esAdminOTecnico());
        return "tickets/listado";
    }
    
    /**
     * Muestra el detalle de un ticket específico.
     * USER solo puede ver sus propios tickets.
     */
    @GetMapping("/{id}")
    public String verTicket(@PathVariable String id, Model model, RedirectAttributes redirectAttributes) {
        return servicioTicket.obtenerPorId(id)
                .map(ticket -> {
                    // Verificar permisos
                    if (!puedeVerTicket(ticket)) {
                        throw new AccessDeniedException("No tienes permiso para ver este ticket");
                    }
                    model.addAttribute("ticket", ticket);
                    model.addAttribute("transicionesPosibles", 
                        servicioWorkflow.obtenerTransicionesPosibles(ticket.getEstado()));
                    model.addAttribute("puedeEditar", esAdminOTecnico());
                    return "tickets/detalle";
                })
                .orElseGet(() -> {
                    redirectAttributes.addFlashAttribute("mensaje", "Ticket no encontrado");
                    redirectAttributes.addFlashAttribute("tipoMensaje", "warning");
                    return "redirect:/tickets";
                });
    }
    
    /**
     * Muestra el tablero Kanban de tickets.
     * Solo ADMIN y TECNICO pueden ver el Kanban completo.
     */
    @GetMapping("/kanban")
    @PreAuthorize("hasAnyRole('ADMIN', 'TECNICO')")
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
    @PreAuthorize("hasAnyRole('ADMIN', 'TECNICO')")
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
    @PreAuthorize("hasAnyRole('ADMIN', 'TECNICO')")
    public String mostrarFormularioCrear(Model model) {
        model.addAttribute("ticket", new Ticket());
        model.addAttribute("estados", servicioWorkflow.obtenerEstados());
        model.addAttribute("tecnicos", servicioTecnico.listarActivos());
        // Lista de clientes registrados (usuarios con rol USER) para tracking
        model.addAttribute("clientesRegistrados", servicioUsuario.listarActivosPorRol("USER"));
        return "tickets/crear";
    }
    
    /**
     * Procesa la creación de un nuevo ticket.
     */
    @PostMapping("/crear")
    @PreAuthorize("hasAnyRole('ADMIN', 'TECNICO')")
    public String crearTicket(@ModelAttribute Ticket ticket, 
                              @RequestParam(required = false) Long clienteUsuarioId,
                              RedirectAttributes redirectAttributes) {
        try {
            // Asignar cliente usuario si se seleccionó
            if (clienteUsuarioId != null) {
                servicioUsuario.buscarPorId(clienteUsuarioId)
                    .ifPresent(ticket::setClienteUsuario);
            }
            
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
    @PreAuthorize("hasAnyRole('ADMIN', 'TECNICO')")
    public String mostrarFormularioEditar(@PathVariable String id, Model model, RedirectAttributes redirectAttributes) {
        return servicioTicket.obtenerPorId(id)
                .map(ticket -> {
                    model.addAttribute("ticket", ticket);
                    model.addAttribute("estados", servicioWorkflow.obtenerEstados());
                    model.addAttribute("tecnicos", servicioTecnico.listarActivos());
                    // Lista de clientes registrados (usuarios con rol USER) para tracking
                    model.addAttribute("clientesRegistrados", servicioUsuario.listarActivosPorRol("USER"));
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
    @PreAuthorize("hasAnyRole('ADMIN', 'TECNICO')")
    public String actualizarTicket(@PathVariable String id, @ModelAttribute Ticket ticket, 
                                   @RequestParam(required = false) Long clienteUsuarioId,
                                   RedirectAttributes redirectAttributes) {
        try {
            ticket.setId(id);
            
            // Asignar o quitar cliente usuario según selección
            if (clienteUsuarioId != null) {
                servicioUsuario.buscarPorId(clienteUsuarioId)
                    .ifPresent(ticket::setClienteUsuario);
            } else {
                ticket.setClienteUsuario(null);
            }
            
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
    @PreAuthorize("hasAnyRole('ADMIN', 'TECNICO')")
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
