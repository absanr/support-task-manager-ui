package com.soporti.app.taskmanager.service;

import com.soporti.app.taskmanager.model.Tecnico;
import com.soporti.app.taskmanager.repository.TecnicoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Servicio para gestionar técnicos.
 */
@Service
@RequiredArgsConstructor
public class ServicioTecnico {
    
    private final TecnicoRepository tecnicoRepository;
    
    /**
     * Listar todos los técnicos
     */
    public List<Tecnico> listarTodos() {
        return tecnicoRepository.findAll();
    }
    
    /**
     * Listar solo técnicos activos
     */
    public List<Tecnico> listarActivos() {
        return tecnicoRepository.findByActivoTrue();
    }
    
    /**
     * Buscar técnico por ID
     */
    public Optional<Tecnico> buscarPorId(Long id) {
        return tecnicoRepository.findById(id);
    }
    
    /**
     * Buscar técnico por código
     */
    public Optional<Tecnico> buscarPorCodigo(String codigo) {
        return tecnicoRepository.findByCodigo(codigo);
    }
    
    /**
     * Buscar técnico por email
     */
    public Optional<Tecnico> buscarPorEmail(String email) {
        return tecnicoRepository.findByEmail(email);
    }
    
    /**
     * Buscar técnico por ID de usuario
     */
    public Optional<Tecnico> buscarPorUsuarioId(Long usuarioId) {
        return tecnicoRepository.findByUsuarioId(usuarioId);
    }
    
    /**
     * Crear nuevo técnico con código auto-generado
     */
    @Transactional
    public Tecnico crear(Tecnico tecnico) {
        // Generar código secuencial si no existe
        if (tecnico.getCodigo() == null || tecnico.getCodigo().isEmpty()) {
            tecnico.setCodigo(generarCodigoSecuencial());
        }
        
        return tecnicoRepository.save(tecnico);
    }
    
    /**
     * Actualizar técnico existente
     */
    @Transactional
    public Tecnico actualizar(String codigo, Tecnico tecnicoActualizado) {
        return tecnicoRepository.findByCodigo(codigo)
            .map(tecnicoExistente -> {
                // Preservar el ID para hacer UPDATE en lugar de INSERT
                tecnicoActualizado.setId(tecnicoExistente.getId());
                tecnicoActualizado.setCodigo(codigo);
                tecnicoActualizado.setFechaRegistro(tecnicoExistente.getFechaRegistro());
                return tecnicoRepository.save(tecnicoActualizado);
            })
            .orElseThrow(() -> new RuntimeException("Técnico no encontrado: " + codigo));
    }
    
    /**
     * Activar/desactivar técnico (soft delete)
     */
    @Transactional
    public void cambiarEstado(String codigo, boolean activo) {
        tecnicoRepository.findByCodigo(codigo)
            .ifPresent(tecnico -> {
                tecnico.setActivo(activo);
                tecnicoRepository.save(tecnico);
            });
    }
    
    /**
     * Eliminar técnico permanentemente
     */
    @Transactional
    public void eliminar(String codigo) {
        tecnicoRepository.findByCodigo(codigo)
            .ifPresent(tecnicoRepository::delete);
    }
    
    /**
     * Buscar técnicos por especialidad
     */
    public List<Tecnico> buscarPorEspecialidad(String especialidad) {
        return tecnicoRepository.findByEspecialidad(especialidad);
    }
    
    /**
     * Buscar técnicos por nivel
     */
    public List<Tecnico> buscarPorNivel(String nivel) {
        return tecnicoRepository.findByNivel(nivel);
    }
    
    /**
     * Buscar técnicos por nombre (búsqueda parcial)
     */
    public List<Tecnico> buscarPorNombre(String nombre) {
        return tecnicoRepository.findByNombreContainingIgnoreCase(nombre);
    }
    
    /**
     * Obtener técnicos activos por especialidad
     */
    public List<Tecnico> listarActivosPorEspecialidad(String especialidad) {
        return tecnicoRepository.findByActivoTrueAndEspecialidad(especialidad);
    }
    
    /**
     * Contar técnicos activos
     */
    public long contarActivos() {
        return tecnicoRepository.countByActivoTrue();
    }
    
    /**
     * Verificar si existe email
     */
    public boolean existeEmail(String email) {
        return tecnicoRepository.existsByEmail(email);
    }
    
    /**
     * Verificar si existe técnico asociado a un usuario
     */
    public boolean existeUsuario(Long usuarioId) {
        return tecnicoRepository.existsByUsuarioId(usuarioId);
    }
    
    /**
     * Listar técnicos con capacidad disponible
     */
    public List<Tecnico> listarConCapacidad() {
        return tecnicoRepository.findTecnicosConCapacidad();
    }
    
    /**
     * Buscar técnicos por nivel y especialidad
     */
    public List<Tecnico> buscarPorNivelYEspecialidad(String nivel, String especialidad) {
        return tecnicoRepository.findByNivelAndEspecialidad(nivel, especialidad);
    }
    
    /**
     * Generar código secuencial TEC-001, TEC-002, etc.
     */
    private String generarCodigoSecuencial() {
        Optional<Tecnico> ultimoTecnico = tecnicoRepository.findLastTecnico();
        
        if (ultimoTecnico.isPresent()) {
            String ultimoCodigo = ultimoTecnico.get().getCodigo();
            int numero = Integer.parseInt(ultimoCodigo.substring(4)); // Extrae después de "TEC-"
            return String.format("TEC-%03d", numero + 1);
        }
        
        return "TEC-001";
    }
}
