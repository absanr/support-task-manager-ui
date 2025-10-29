package com.soporti.app.taskmanager.service;

import com.soporti.app.taskmanager.model.Repuesto;
import com.soporti.app.taskmanager.repository.RepuestoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Servicio que gestiona el inventario de repuestos con persistencia en MySQL.
 * Utiliza Spring Data JPA para operaciones CRUD.
 */
@Service
@Transactional
public class ServicioRepuesto {
    
    @Autowired
    private RepuestoRepository repuestoRepository;
    
    /**
     * Obtiene todos los repuestos.
     */
    public List<Repuesto> obtenerTodos() {
        return repuestoRepository.findAll();
    }
    
    /**
     * Obtiene un repuesto por su código.
     */
    public Optional<Repuesto> obtenerPorCodigo(String codigo) {
        return repuestoRepository.findByCodigo(codigo);
    }
    
    /**
     * Cuenta repuestos con stock bajo (menor o igual a 3 unidades).
     */
    public long contarStockBajo() {
        return repuestoRepository.findByCantidadDisponibleLessThanEqual(3).size();
    }
    
    /**
     * Crea un nuevo repuesto.
     * @param repuesto Repuesto a crear
     * @return El repuesto creado
     */
    public Repuesto crear(Repuesto repuesto) {
        if (repuesto.getCodigo() == null || repuesto.getCodigo().isEmpty()) {
            // Generar código secuencial REP-001, REP-002, etc.
            repuesto.setCodigo(generarCodigoSecuencial());
        }
        
        // Validar que no exista un repuesto con el mismo código
        if (repuestoRepository.existsByCodigo(repuesto.getCodigo())) {
            throw new IllegalArgumentException("Ya existe un repuesto con el código: " + repuesto.getCodigo());
        }
        
        return repuestoRepository.save(repuesto);
    }
    
    /**
     * Actualiza un repuesto existente.
     * @param repuestoActualizado Repuesto con los datos actualizados
     * @return true si se actualizó, false si no se encontró
     */
    public boolean actualizar(Repuesto repuestoActualizado) {
        Optional<Repuesto> existente = repuestoRepository.findByCodigo(repuestoActualizado.getCodigo());
        if (existente.isPresent()) {
            // IMPORTANTE: Copiar el ID del repuesto existente para que JPA haga UPDATE en lugar de INSERT
            Repuesto repuestoExistente = existente.get();
            repuestoActualizado.setId(repuestoExistente.getId());
            
            // Preservar fechas de creación
            if (repuestoActualizado.getFechaCreacion() == null) {
                repuestoActualizado.setFechaCreacion(repuestoExistente.getFechaCreacion());
            }
            
            repuestoRepository.save(repuestoActualizado);
            return true;
        }
        return false;
    }
    
    /**
     * Elimina un repuesto por su código.
     * @param codigo Código del repuesto a eliminar
     * @return true si se eliminó, false si no se encontró
     */
    public boolean eliminar(String codigo) {
        Optional<Repuesto> repuesto = repuestoRepository.findByCodigo(codigo);
        if (repuesto.isPresent()) {
            repuestoRepository.delete(repuesto.get());
            return true;
        }
        return false;
    }
    
    /**
     * Genera un código secuencial para repuestos: REP-001, REP-002, etc.
     * @return Código secuencial único
     */
    private String generarCodigoSecuencial() {
        // Buscar el mayor número válido en códigos REP-XXX
        int mayorNumero = 0;
        
        List<Repuesto> todosRepuestos = repuestoRepository.findAll();
        for (Repuesto r : todosRepuestos) {
            String codigo = r.getCodigo();
            if (codigo != null && codigo.startsWith("REP-")) {
                try {
                    String numeroStr = codigo.substring(4);
                    // Solo considerar códigos numéricos de 3 dígitos
                    if (numeroStr.matches("\\d{3}")) {
                        int numero = Integer.parseInt(numeroStr);
                        if (numero > mayorNumero) {
                            mayorNumero = numero;
                        }
                    }
                } catch (NumberFormatException e) {
                    // Ignorar códigos que no sean numéricos
                }
            }
        }
        
        // Generar siguiente número con formato REP-001
        int siguienteNumero = mayorNumero + 1;
        return String.format("REP-%03d", siguienteNumero);
    }
}
