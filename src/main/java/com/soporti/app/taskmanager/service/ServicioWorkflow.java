package com.soporti.app.taskmanager.service;

import com.soporti.app.taskmanager.model.HistorialTicket;
import com.soporti.app.taskmanager.model.Ticket;
import com.soporti.app.taskmanager.model.Transicion;
import com.soporti.app.taskmanager.model.Workflow;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Servicio que gestiona el flujo de trabajo (workflow) de estados de tickets.
 * Valida transiciones y registra cambios en el historial.
 */
@Service
public class ServicioWorkflow {
    
    private final Workflow workflow;
    private final ServicioTicket servicioTicket;
    
    public ServicioWorkflow(ServicioTicket servicioTicket) {
        this.servicioTicket = servicioTicket;
        this.workflow = inicializarWorkflow();
    }
    
    /**
     * Inicializa el workflow con los estados y transiciones definidos.
     */
    private Workflow inicializarWorkflow() {
        List<String> estados = List.of(
            "Backlog",
            "Asignado",
            "En diagnóstico",
            "En reparación",
            "En espera",
            "En prueba",
            "Listo para entrega",
            "Entregado",
            "Cerrado"
        );
        
        Map<String, List<String>> transiciones = new HashMap<>();
        transiciones.put("Backlog", List.of("Asignado", "Cerrado"));
        transiciones.put("Asignado", List.of("En diagnóstico", "En espera", "Cerrado"));
        transiciones.put("En diagnóstico", List.of("En reparación", "En espera", "Cerrado"));
        transiciones.put("En reparación", List.of("En prueba", "En espera", "Cerrado"));
        transiciones.put("En espera", List.of("Asignado", "En diagnóstico", "En reparación", "Cerrado"));
        transiciones.put("En prueba", List.of("Listo para entrega", "En reparación", "Cerrado"));
        transiciones.put("Listo para entrega", List.of("Entregado", "En reparación", "Cerrado"));
        transiciones.put("Entregado", List.of("Cerrado"));
        transiciones.put("Cerrado", List.of());
        
        return new Workflow(estados, transiciones);
    }
    
    /**
     * Obtiene el workflow configurado.
     */
    public Workflow obtenerWorkflow() {
        return workflow;
    }
    
    /**
     * Obtiene todos los estados posibles.
     */
    public List<String> obtenerEstados() {
        return workflow.getEstados();
    }
    
    /**
     * Obtiene las transiciones posibles desde un estado.
     */
    public List<String> obtenerTransicionesPosibles(String estadoActual) {
        return workflow.obtenerTransicionesPosibles(estadoActual);
    }
    
    /**
     * Valida si una transición es permitida.
     */
    public boolean validarTransicion(String estadoActual, String estadoNuevo) {
        return workflow.esTransicionValida(estadoActual, estadoNuevo);
    }
    
    /**
     * Ejecuta una transición de estado en un ticket.
     * Valida la transición, actualiza el estado y registra en el historial.
     * 
     * @param transicion Datos de la transición
     * @return true si se ejecutó exitosamente
     */
    public boolean ejecutarTransicion(Transicion transicion) {
        // Validar datos de entrada
        if (transicion == null || !transicion.esValida()) {
            return false;
        }
        
        // Obtener ticket
        Ticket ticket = servicioTicket.obtenerPorId(transicion.getIdTicket()).orElse(null);
        if (ticket == null) {
            return false;
        }
        
        // Validar que el ticket no esté bloqueado
        if (ticket.isBloqueado()) {
            return false; // No permitir cambios de estado en tickets bloqueados
        }
        
        // Validar que el estado actual coincida
        if (!ticket.getEstado().equals(transicion.getEstadoOrigen())) {
            return false;
        }
        
        // Validar la transición en el workflow
        if (!workflow.esTransicionValida(transicion.getEstadoOrigen(), transicion.getEstadoDestino())) {
            return false;
        }
        
        // Actualizar el estado del ticket
        ticket.setEstado(transicion.getEstadoDestino());
        
        // Registrar en el historial
        HistorialTicket registro = new HistorialTicket();
        // fechaHora se auto-genera con @PrePersist
        registro.setEstadoAnterior(transicion.getEstadoOrigen());
        registro.setEstadoNuevo(transicion.getEstadoDestino());
        registro.setUsuario(transicion.getUsuario() != null ? transicion.getUsuario() : "sistema");
        registro.setNota(transicion.getComentario());
        
        ticket.getHistorial().add(registro);
        
        // Si el ticket pasa a estado final, registrar fecha de fin
        if ("Entregado".equals(transicion.getEstadoDestino()) || "Cerrado".equals(transicion.getEstadoDestino())) {
            if (ticket.getFechaFin() == null) {
                ticket.setFechaFin(LocalDateTime.now().toLocalDate());
                ticket.setDuracionHoras(ticket.calcularHorasTranscurridas());
            }
        }
        
        // Actualizar en el servicio
        servicioTicket.actualizarTicket(ticket);
        
        return true;
    }
    
    /**
     * Obtiene tickets agrupados por estado para el tablero Kanban.
     */
    public Map<String, List<Ticket>> obtenerTicketsPorEstado() {
        Map<String, List<Ticket>> ticketsPorEstado = new HashMap<>();
        
        for (String estado : workflow.getEstados()) {
            List<Ticket> ticketsEnEstado = servicioTicket.obtenerTodos().stream()
                    .filter(t -> estado.equals(t.getEstado()))
                    .toList();
            ticketsPorEstado.put(estado, ticketsEnEstado);
        }
        
        return ticketsPorEstado;
    }
}
