package com.soporti.app.taskmanager.repository;

import com.soporti.app.taskmanager.model.Tecnico;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repositorio para gestionar técnicos.
 */
@Repository
public interface TecnicoRepository extends JpaRepository<Tecnico, Long> {
    
    /**
     * Buscar técnico por código único
     */
    Optional<Tecnico> findByCodigo(String codigo);
    
    /**
     * Buscar técnico por email
     */
    Optional<Tecnico> findByEmail(String email);
    
    /**
     * Buscar técnico por usuario asociado
     */
    Optional<Tecnico> findByUsuarioId(Long usuarioId);
    
    /**
     * Listar solo técnicos activos
     */
    List<Tecnico> findByActivoTrue();
    
    /**
     * Buscar técnicos por especialidad
     */
    List<Tecnico> findByEspecialidad(String especialidad);
    
    /**
     * Buscar técnicos por nivel
     */
    List<Tecnico> findByNivel(String nivel);
    
    /**
     * Buscar técnicos cuyo nombre contenga el texto
     */
    List<Tecnico> findByNombreContainingIgnoreCase(String nombre);
    
    /**
     * Obtener el último técnico para generar código secuencial
     */
    @Query("SELECT t FROM Tecnico t ORDER BY t.id DESC LIMIT 1")
    Optional<Tecnico> findLastTecnico();
    
    /**
     * Contar técnicos activos
     */
    long countByActivoTrue();
    
    /**
     * Verificar si existe un técnico con ese email
     */
    boolean existsByEmail(String email);
    
    /**
     * Verificar si existe un técnico asociado a un usuario
     */
    boolean existsByUsuarioId(Long usuarioId);
    
    /**
     * Listar técnicos activos por especialidad
     */
    List<Tecnico> findByActivoTrueAndEspecialidad(String especialidad);
    
    /**
     * Listar técnicos con capacidad disponible (menos de 10 tickets)
     */
    @Query("SELECT t FROM Tecnico t WHERE t.activo = true AND t.ticketsAsignados < 10")
    List<Tecnico> findTecnicosConCapacidad();
    
    /**
     * Listar técnicos por nivel y especialidad
     */
    List<Tecnico> findByNivelAndEspecialidad(String nivel, String especialidad);
}
