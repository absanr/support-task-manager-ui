package com.soporti.app.taskmanager.service;

import com.soporti.app.taskmanager.model.Ticket;
import com.soporti.app.taskmanager.model.TransicionEstado;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Servicio que gestiona los tickets de soporte técnico en memoria.
 */
@Service
public class ServicioTicket {
    
    private final List<Ticket> tickets = new ArrayList<>();
    
    public ServicioTicket() {
        cargarDatosIniciales();
    }
    
    /**
     * Carga datos simulados de tickets en memoria.
     */
    private void cargarDatosIniciales() {
        tickets.add(crearTicket("T-2001", "Juan Pérez", "Laptop Dell", "No enciende", "Asignado", "Luis", 
            "Alta", "Hardware", Arrays.asList("arranque", "fuente"), false, "", 72, 
            "2025-09-01", "2025-09-10", "", 0.0));
        
        tickets.add(crearTicket("T-2002", "Ana Torres", "Impresora HP", "Atasco de papel", "Backlog", "", 
            "Media", "Periféricos", Arrays.asList("impresora"), false, "", 48, 
            "2025-09-02", "2025-09-12", "", 0.0));
        
        tickets.add(crearTicket("T-2003", "Ricardo Lima", "PC Lenovo", "Lento al iniciar", "Listo para entrega", "María", 
            "Media", "Software", Arrays.asList("rendimiento"), false, "", 72, 
            "2025-08-30", "2025-09-05", "2025-09-04", 2.3));
        
        tickets.add(crearTicket("T-2004", "Empresa ACME", "Servidor", "Actualización pendiente", "Asignado", "Diego", 
            "Alta", "Software", Arrays.asList("parcheo"), false, "", 96, 
            "2025-09-03", "2025-09-15", "", 0.0));
        
        tickets.add(crearTicket("T-2005", "Laura Gómez", "MacBook Pro", "Batería no carga", "Entregado", "Claudia", 
            "Alta", "Hardware", Arrays.asList("batería"), false, "", 72, 
            "2025-08-28", "2025-09-03", "2025-09-02", 3.0));
        
        tickets.add(crearTicket("T-2006", "Gonzalo Ruiz", "PC ASUS", "Ruido en ventilador", "Backlog", "", 
            "Baja", "Hardware", Arrays.asList("ventilación"), false, "", 120, 
            "2025-09-04", "2025-09-18", "", 0.0));
        
        tickets.add(crearTicket("T-2007", "María Cieza", "All-in-One HP", "Pantalla parpadea", "Asignado", "Luis", 
            "Media", "Hardware", Arrays.asList("pantalla"), false, "", 72, 
            "2025-09-01", "2025-09-09", "", 0.0));
        
        tickets.add(crearTicket("T-2008", "Servicios XYZ", "Router Cisco", "Intermitencia de red", "Listo para entrega", "Diego", 
            "Crítica", "Redes", Arrays.asList("router", "latencia"), false, "", 24, 
            "2025-08-29", "2025-09-01", "2025-09-01", 1.8));
        
        tickets.add(crearTicket("T-2009", "Carmen Vidal", "Laptop Acer", "Teclado no responde", "Backlog", "", 
            "Media", "Hardware", Arrays.asList("teclado"), false, "", 72, 
            "2025-09-05", "2025-09-20", "", 0.0));
        
        tickets.add(crearTicket("T-2010", "Pedro Ramos", "Impresora Epson", "Tinta baja", "Entregado", "María", 
            "Baja", "Periféricos", Arrays.asList("mantenimiento"), false, "", 24, 
            "2025-08-30", "2025-09-02", "2025-09-02", 2.4));
        
        tickets.add(crearTicket("T-2011", "SoftPlus", "Servidor Linux", "Disco casi lleno", "Asignado", "Claudia", 
            "Crítica", "Software", Arrays.asList("almacenamiento"), true, "Esperando ventana de mantenimiento", 120, 
            "2025-09-02", "2025-09-22", "", 0.0));
        
        tickets.add(crearTicket("T-2012", "Tienda ABC", "POS Verifone", "No procesa pagos", "Listo para entrega", "Luis", 
            "Alta", "Software", Arrays.asList("pos", "pagos"), false, "", 48, 
            "2025-08-31", "2025-09-06", "2025-09-05", 2.1));
    }
    
    /**
     * Método auxiliar para crear un ticket.
     */
    private Ticket crearTicket(String id, String cliente, String equipo, String descripcion, 
                               String estado, String tecnicoAsignado, String prioridad, String categoria,
                               List<String> etiquetas, boolean bloqueado, String motivoBloqueo,
                               int slaHoras, String fechaInicio, String fechaLimite, 
                               String fechaFin, double duracionHoras) {
        Ticket ticket = new Ticket();
        ticket.setId(id);
        ticket.setCliente(cliente);
        ticket.setEquipo(equipo);
        ticket.setDescripcion(descripcion);
        ticket.setEstado(estado);
        ticket.setTecnicoAsignado(tecnicoAsignado);
        ticket.setPrioridad(prioridad);
        ticket.setCategoria(categoria);
        ticket.setEtiquetas(etiquetas);
        ticket.setBloqueado(bloqueado);
        ticket.setMotivoBloqueo(motivoBloqueo);
        ticket.setSlaHoras(slaHoras);
        ticket.setFechaInicio(fechaInicio);
        ticket.setFechaLimite(fechaLimite);
        ticket.setFechaFin(fechaFin);
        ticket.setDuracionHoras(duracionHoras);
        ticket.setHistorial(new ArrayList<>());
        
        // Inicializar fecha de creación basada en la fechaInicio
        if (fechaInicio != null && !fechaInicio.isEmpty()) {
            try {
                LocalDate fechaInicioDate = LocalDate.parse(fechaInicio);
                ticket.setFechaCreacion(LocalDateTime.of(fechaInicioDate, LocalTime.of(9, 0)));
            } catch (Exception e) {
                ticket.setFechaCreacion(LocalDateTime.now());
            }
        } else {
            ticket.setFechaCreacion(LocalDateTime.now());
        }
        
        // Inicializar historial de transiciones si el ticket no está en Backlog
        List<TransicionEstado> transiciones = new ArrayList<>();
        if (!"Backlog".equals(estado) && !estado.isEmpty()) {
            // Si el ticket está asignado, agregar transición de Backlog a Asignado
            if ("Asignado".equals(estado)) {
                TransicionEstado transicion = new TransicionEstado();
                transicion.setFecha(ticket.getFechaCreacion().plusHours(1));
                transicion.setEstadoOrigen("Backlog");
                transicion.setEstadoDestino("Asignado");
                transicion.setUsuario(tecnicoAsignado != null && !tecnicoAsignado.isEmpty() ? tecnicoAsignado : "Sistema");
                transicion.setComentario("Ticket asignado a técnico");
                transiciones.add(transicion);
            }
            // Si está en estado de entrega o entregado, agregar cadena de transiciones
            else if ("Listo para entrega".equals(estado) || "Entregado".equals(estado)) {
                // Backlog -> Asignado
                TransicionEstado trans1 = new TransicionEstado();
                trans1.setFecha(ticket.getFechaCreacion().plusHours(1));
                trans1.setEstadoOrigen("Backlog");
                trans1.setEstadoDestino("Asignado");
                trans1.setUsuario(tecnicoAsignado != null ? tecnicoAsignado : "Sistema");
                trans1.setComentario("Ticket asignado");
                transiciones.add(trans1);
                
                // Asignado -> Listo para entrega
                TransicionEstado trans2 = new TransicionEstado();
                trans2.setFecha(ticket.getFechaCreacion().plusDays(1));
                trans2.setEstadoOrigen("Asignado");
                trans2.setEstadoDestino("Listo para entrega");
                trans2.setUsuario(tecnicoAsignado != null ? tecnicoAsignado : "Sistema");
                trans2.setComentario("Reparación completada");
                transiciones.add(trans2);
                
                // Si está entregado, agregar última transición
                if ("Entregado".equals(estado)) {
                    TransicionEstado trans3 = new TransicionEstado();
                    trans3.setFecha(ticket.getFechaCreacion().plusDays(2));
                    trans3.setEstadoOrigen("Listo para entrega");
                    trans3.setEstadoDestino("Entregado");
                    trans3.setUsuario(tecnicoAsignado != null ? tecnicoAsignado : "Sistema");
                    trans3.setComentario("Entregado al cliente");
                    transiciones.add(trans3);
                }
            }
        }
        ticket.setHistorialTransiciones(transiciones);
        
        return ticket;
    }
    
    /**
     * Obtiene todos los tickets.
     */
    public List<Ticket> obtenerTodos() {
        return new ArrayList<>(tickets);
    }
    
    /**
     * Obtiene un ticket por su identificador.
     */
    public Optional<Ticket> obtenerPorId(String id) {
        return tickets.stream()
                .filter(t -> t.getId().equals(id))
                .findFirst();
    }
    
    /**
     * Obtiene los últimos tickets limitados a una cantidad específica.
     */
    public List<Ticket> obtenerUltimos(int cantidad) {
        return tickets.stream()
                .limit(cantidad)
                .collect(Collectors.toList());
    }
    
    /**
     * Cuenta tickets pendientes (Backlog, Asignado).
     */
    public long contarPendientes() {
        return tickets.stream()
                .filter(t -> t.getEstado().equals("Backlog") || t.getEstado().equals("Asignado"))
                .count();
    }
    
    /**
     * Cuenta tickets en progreso (En diagnóstico, En reparación, En espera, En prueba).
     */
    public long contarEnProgreso() {
        return tickets.stream()
                .filter(t -> t.getEstado().equals("En diagnóstico") 
                        || t.getEstado().equals("En reparación")
                        || t.getEstado().equals("En espera")
                        || t.getEstado().equals("En prueba"))
                .count();
    }
    
    /**
     * Cuenta tickets cerrados (Listo para entrega, Entregado, Cerrado).
     */
    public long contarCerrados() {
        return tickets.stream()
                .filter(t -> t.getEstado().equals("Listo para entrega") 
                        || t.getEstado().equals("Entregado")
                        || t.getEstado().equals("Cerrado"))
                .count();
    }
    
    /**
     * Actualiza un ticket existente en la lista.
     */
    public boolean actualizarTicket(Ticket ticketActualizado) {
        if (ticketActualizado == null || ticketActualizado.getId() == null) {
            return false;
        }
        
        for (int i = 0; i < tickets.size(); i++) {
            if (tickets.get(i).getId().equals(ticketActualizado.getId())) {
                tickets.set(i, ticketActualizado);
                return true;
            }
        }
        
        return false;
    }
    
    /**
     * Cuenta tickets en riesgo de incumplir SLA (más del 80% del tiempo consumido).
     */
    public long contarEnRiesgoSLA() {
        return tickets.stream()
                .filter(Ticket::estaEnRiesgoSLA)
                .count();
    }
    
    /**
     * Cuenta tickets que han vencido el SLA.
     */
    public long contarSLAVencido() {
        return tickets.stream()
                .filter(Ticket::haVencidoSLA)
                .count();
    }
    
    /**
     * Calcula el tiempo promedio de resolución en horas.
     */
    public double calcularTiempoPromedioResolucion() {
        return tickets.stream()
                .filter(Ticket::estaFinalizado)
                .mapToDouble(Ticket::getDuracionHoras)
                .average()
                .orElse(0.0);
    }
    
    /**
     * Crea un nuevo ticket.
     * @param ticket Ticket a crear
     * @return El ticket creado con ID asignado
     */
    public Ticket crear(Ticket ticket) {
        if (ticket.getId() == null || ticket.getId().isEmpty()) {
            // Generar ID único basado en timestamp
            ticket.setId("T-" + System.currentTimeMillis());
        }
        
        // Establecer valores por defecto si no están presentes
        if (ticket.getEstado() == null || ticket.getEstado().isEmpty()) {
            ticket.setEstado("Backlog");
        }
        if (ticket.getFechaInicio() == null || ticket.getFechaInicio().isEmpty()) {
            ticket.setFechaInicio(java.time.LocalDate.now().toString());
        }
        if (ticket.getSlaHoras() == 0) {
            ticket.setSlaHoras(72);
        }
        if (ticket.getHistorial() == null) {
            ticket.setHistorial(new ArrayList<>());
        }
        
        // Inicializar fecha de creación
        if (ticket.getFechaCreacion() == null) {
            ticket.setFechaCreacion(LocalDateTime.now());
        }
        
        // Inicializar historial de transiciones
        if (ticket.getHistorialTransiciones() == null) {
            ticket.setHistorialTransiciones(new ArrayList<>());
        }
        
        tickets.add(ticket);
        return ticket;
    }
    
    /**
     * Elimina un ticket por su ID.
     * @param id ID del ticket a eliminar
     * @return true si se eliminó, false si no se encontró
     */
    public boolean eliminar(String id) {
        return tickets.removeIf(ticket -> ticket.getId().equals(id));
    }
}
