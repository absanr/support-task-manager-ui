package com.soporti.app.taskmanager.repository;

import com.soporti.app.taskmanager.model.Ticket;
import com.soporti.app.taskmanager.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repositorio Spring Data JPA para la entidad Ticket.
 * Proporciona operaciones CRUD y consultas personalizadas.
 */
@Repository
public interface TicketRepository extends JpaRepository<Ticket, Long> {
    
    /**
     * Busca un ticket por su identificador público (id String como "TK-2001").
     * @param id identificador público del ticket
     * @return Optional con el ticket si existe
     */
    Optional<Ticket> findById(String id);
    
    /**
     * Busca todos los tickets por estado.
     * @param estado estado del ticket (ej: "Pendiente", "En diagnóstico")
     * @return lista de tickets con ese estado
     */
    List<Ticket> findByEstado(String estado);
    
    /**
     * Busca todos los tickets asignados a un técnico específico.
     * @param tecnico nombre del técnico asignado
     * @return lista de tickets asignados al técnico
     */
    List<Ticket> findByTecnicoAsignado(String tecnico);
    
    /**
     * Busca tickets por prioridad.
     * @param prioridad prioridad del ticket (ej: "Alta", "Media", "Baja")
     * @return lista de tickets con esa prioridad
     */
    List<Ticket> findByPrioridad(String prioridad);
    
    /**
     * Busca tickets por cliente.
     * @param cliente nombre del cliente
     * @return lista de tickets del cliente
     */
    List<Ticket> findByClienteContainingIgnoreCase(String cliente);
    
    /**
     * Busca tickets creados por un usuario específico.
     * @param usuario usuario que creó los tickets
     * @return lista de tickets creados por el usuario
     */
    List<Ticket> findByCreadoPor(Usuario usuario);
    
    /**
     * Busca tickets creados por un usuario específico (por ID).
     * @param usuarioId ID del usuario
     * @return lista de tickets creados por el usuario
     */
    List<Ticket> findByCreadoPorId(Long usuarioId);
    
    /**
     * Busca tickets asociados a un cliente usuario (para tracking del USER).
     * @param clienteUsuario usuario cliente
     * @return lista de tickets del cliente
     */
    List<Ticket> findByClienteUsuario(Usuario clienteUsuario);
    
    /**
     * Busca tickets asociados a un cliente usuario por ID.
     * @param clienteUsuarioId ID del usuario cliente
     * @return lista de tickets del cliente
     */
    List<Ticket> findByClienteUsuarioId(Long clienteUsuarioId);
    
    /**
     * Busca tickets por estado y técnico asignado.
     * @param estado estado del ticket
     * @param tecnicoAsignado nombre del técnico
     * @return lista de tickets filtrados
     */
    List<Ticket> findByEstadoAndTecnicoAsignado(String estado, String tecnicoAsignado);
    
    /**
     * Cuenta tickets por estado.
     * @param estado estado a contar
     * @return cantidad de tickets con ese estado
     */
    long countByEstado(String estado);
    
    /**
     * Obtiene el último ticket creado para generar IDs secuenciales.
     * @return último ticket por ID numérico
     */
    @Query("SELECT t FROM Ticket t ORDER BY t.idNumerico DESC LIMIT 1")
    Optional<Ticket> findLastTicket();
    
    /**
     * Verifica si existe un ticket con un id público específico.
     * @param id identificador público
     * @return true si existe
     */
    boolean existsById(String id);
}
