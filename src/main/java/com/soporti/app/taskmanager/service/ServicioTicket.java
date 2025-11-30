package com.soporti.app.taskmanager.service;

import com.soporti.app.taskmanager.model.Ticket;
import com.soporti.app.taskmanager.model.Usuario;
import com.soporti.app.taskmanager.repository.TicketRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Servicio que gestiona los tickets de soporte técnico con persistencia en MySQL.
 * Utiliza Spring Data JPA para operaciones CRUD.
 */
@Service
@Transactional
public class ServicioTicket {
    
    @Autowired
    private TicketRepository ticketRepository;
    
    /**
     * Obtiene todos los tickets.
     */
    public List<Ticket> obtenerTodos() {
        return ticketRepository.findAll();
    }
    
    /**
     * Obtiene tickets creados por un usuario específico.
     * @param usuarioId ID del usuario
     * @return lista de tickets del usuario
     */
    public List<Ticket> obtenerPorUsuario(Long usuarioId) {
        return ticketRepository.findByCreadoPorId(usuarioId);
    }
    
    /**
     * Obtiene tickets asociados a un cliente usuario (para tracking del USER).
     * @param clienteUsuarioId ID del usuario cliente
     * @return lista de tickets del cliente
     */
    public List<Ticket> obtenerPorClienteUsuario(Long clienteUsuarioId) {
        return ticketRepository.findByClienteUsuarioId(clienteUsuarioId);
    }
    
    /**
     * Obtiene tickets asociados a un cliente usuario (para tracking del USER).
     * @param clienteUsuario Usuario cliente
     * @return lista de tickets del cliente
     */
    public List<Ticket> obtenerPorClienteUsuario(Usuario clienteUsuario) {
        return ticketRepository.findByClienteUsuario(clienteUsuario);
    }
    
    /**
     * Obtiene un ticket por su identificador.
     */
    public Optional<Ticket> obtenerPorId(String id) {
        return ticketRepository.findById(id);
    }
    
    /**
     * Obtiene los últimos tickets limitados a una cantidad específica.
     */
    public List<Ticket> obtenerUltimos(int cantidad) {
        return ticketRepository.findAll().stream()
                .limit(cantidad)
                .collect(Collectors.toList());
    }
    
    /**
     * Cuenta tickets pendientes (Backlog, Asignado).
     */
    public long contarPendientes() {
        return ticketRepository.countByEstado("Backlog") + ticketRepository.countByEstado("Asignado");
    }
    
    /**
     * Cuenta tickets en progreso (En diagnóstico, En reparación, En espera, En prueba).
     */
    public long contarEnProgreso() {
        return ticketRepository.countByEstado("En diagnóstico")
                + ticketRepository.countByEstado("En reparación")
                + ticketRepository.countByEstado("En espera")
                + ticketRepository.countByEstado("En prueba");
    }
    
    /**
     * Cuenta tickets cerrados (Listo para entrega, Entregado, Cerrado).
     */
    public long contarCerrados() {
        return ticketRepository.countByEstado("Listo para entrega")
                + ticketRepository.countByEstado("Entregado")
                + ticketRepository.countByEstado("Cerrado");
    }
    
    /**
     * Actualiza un ticket existente en la base de datos.
     */
    public boolean actualizarTicket(Ticket ticketActualizado) {
        if (ticketActualizado == null || ticketActualizado.getId() == null) {
            return false;
        }
        
        Optional<Ticket> existente = ticketRepository.findById(ticketActualizado.getId());
        if (existente.isPresent()) {
            // IMPORTANTE: Copiar el ID numérico del ticket existente para que JPA haga UPDATE
            Ticket ticketExistente = existente.get();
            ticketActualizado.setIdNumerico(ticketExistente.getIdNumerico());
            
            // Preservar fecha de creación si no viene en el objeto actualizado
            if (ticketActualizado.getFechaCreacion() == null) {
                ticketActualizado.setFechaCreacion(ticketExistente.getFechaCreacion());
            }
            
            ticketRepository.save(ticketActualizado);
            return true;
        }
        
        return false;
    }
    
    /**
     * Cuenta tickets en riesgo de incumplir SLA (más del 80% del tiempo consumido).
     */
    public long contarEnRiesgoSLA() {
        return ticketRepository.findAll().stream()
                .filter(Ticket::estaEnRiesgoSLA)
                .count();
    }
    
    /**
     * Cuenta tickets que han vencido el SLA.
     */
    public long contarSLAVencido() {
        return ticketRepository.findAll().stream()
                .filter(Ticket::haVencidoSLA)
                .count();
    }
    
    /**
     * Calcula el tiempo promedio de resolución en horas.
     */
    public double calcularTiempoPromedioResolucion() {
        return ticketRepository.findAll().stream()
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
            // Generar ID único secuencial (TK-2001, TK-2002, etc.)
            String nuevoId = generarIdUnico();
            ticket.setId(nuevoId);
        }
        
        // Establecer valores por defecto si no están presentes
        if (ticket.getEstado() == null || ticket.getEstado().isEmpty()) {
            ticket.setEstado("Backlog");
        }
        if (ticket.getFechaInicio() == null) {
            ticket.setFechaInicio(java.time.LocalDate.now());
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
        
        return ticketRepository.save(ticket);
    }
    
    /**
     * Elimina un ticket por su ID.
     * @param id ID del ticket a eliminar
     * @return true si se eliminó, false si no se encontró
     */
    public boolean eliminar(String id) {
        Optional<Ticket> ticket = ticketRepository.findById(id);
        if (ticket.isPresent()) {
            ticketRepository.delete(ticket.get());
            return true;
        }
        return false;
    }
    
    /**
     * Genera un ID único para el ticket de forma segura.
     * Formato: TK-00001, TK-00002, etc. (5 dígitos con padding).
     * @return ID único en formato TK-XXXXX
     */
    private synchronized String generarIdUnico() {
        // Buscar el mayor número válido en IDs con formato TK-XXXXX (5 dígitos)
        int mayorNumero = 0;
        
        // Obtener todos los tickets y buscar el mayor número secuencial válido
        List<Ticket> todosTickets = ticketRepository.findAll();
        for (Ticket t : todosTickets) {
            String id = t.getId();
            if (id != null && id.startsWith("TK-")) {
                try {
                    String numeroStr = id.substring(3);
                    // Solo considerar IDs numéricos válidos (hasta 99999)
                    int numero = Integer.parseInt(numeroStr);
                    if (numero > mayorNumero && numero < 100000) {
                        mayorNumero = numero;
                    }
                } catch (NumberFormatException e) {
                    // Ignorar IDs que no sean numéricos
                }
            }
        }
        
        // Generar siguiente número secuencial (empezar desde 1 si no hay tickets)
        int siguienteNumero = mayorNumero + 1;
        
        // Formatear con padding de 5 dígitos: 1 -> 00001
        String nuevoId = String.format("TK-%05d", siguienteNumero);
        
        // Verificar que no exista (por seguridad)
        int intentos = 0;
        while (ticketRepository.existsById(nuevoId) && intentos < 100) {
            siguienteNumero++;
            nuevoId = String.format("TK-%05d", siguienteNumero);
            intentos++;
        }
        
        return nuevoId;
    }
}
