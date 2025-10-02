package com.soporti.app.taskmanager.service;

import com.soporti.app.taskmanager.model.Repuesto;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Servicio que gestiona el inventario de repuestos en memoria.
 */
@Service
public class ServicioRepuesto {
    
    private final List<Repuesto> repuestos = new ArrayList<>();
    
    public ServicioRepuesto() {
        cargarDatosIniciales();
    }
    
    /**
     * Carga datos simulados de repuestos en memoria.
     */
    private void cargarDatosIniciales() {
        repuestos.add(new Repuesto("REP-001", "Disco SSD 500GB", 12, "Almacén A"));
        repuestos.add(new Repuesto("REP-002", "Memoria RAM 8GB", 3, "Almacén B"));
        repuestos.add(new Repuesto("REP-003", "Tóner HP 12A", 1, "Almacén B"));
        repuestos.add(new Repuesto("REP-004", "Ventilador CPU", 7, "Almacén C"));
        repuestos.add(new Repuesto("REP-005", "Cable HDMI 2m", 2, "Almacén A"));
        repuestos.add(new Repuesto("REP-006", "Fuente 500W", 5, "Almacén C"));
        repuestos.add(new Repuesto("REP-007", "Mouse USB", 14, "Almacén A"));
        repuestos.add(new Repuesto("REP-008", "Teclado USB", 9, "Almacén A"));
        repuestos.add(new Repuesto("REP-009", "Router WiFi", 4, "Almacén D"));
        repuestos.add(new Repuesto("REP-010", "Pantalla 24\"", 2, "Almacén D"));
    }
    
    /**
     * Obtiene todos los repuestos.
     */
    public List<Repuesto> obtenerTodos() {
        return new ArrayList<>(repuestos);
    }
    
    /**
     * Obtiene un repuesto por su código.
     */
    public Optional<Repuesto> obtenerPorCodigo(String codigo) {
        return repuestos.stream()
                .filter(r -> r.getCodigo().equals(codigo))
                .findFirst();
    }
    
    /**
     * Cuenta repuestos con stock bajo (menor o igual a 3 unidades).
     */
    public long contarStockBajo() {
        return repuestos.stream()
                .filter(r -> r.getStock() <= 3)
                .count();
    }
    
    /**
     * Crea un nuevo repuesto.
     * @param repuesto Repuesto a crear
     * @return El repuesto creado
     */
    public Repuesto crear(Repuesto repuesto) {
        if (repuesto.getCodigo() == null || repuesto.getCodigo().isEmpty()) {
            // Generar código único basado en timestamp
            repuesto.setCodigo("REP-" + System.currentTimeMillis());
        }
        
        // Validar que no exista un repuesto con el mismo código
        boolean existe = repuestos.stream()
                .anyMatch(r -> r.getCodigo().equals(repuesto.getCodigo()));
        
        if (existe) {
            throw new IllegalArgumentException("Ya existe un repuesto con el código: " + repuesto.getCodigo());
        }
        
        repuestos.add(repuesto);
        return repuesto;
    }
    
    /**
     * Actualiza un repuesto existente.
     * @param repuestoActualizado Repuesto con los datos actualizados
     * @return true si se actualizó, false si no se encontró
     */
    public boolean actualizar(Repuesto repuestoActualizado) {
        for (int i = 0; i < repuestos.size(); i++) {
            if (repuestos.get(i).getCodigo().equals(repuestoActualizado.getCodigo())) {
                repuestos.set(i, repuestoActualizado);
                return true;
            }
        }
        return false;
    }
    
    /**
     * Elimina un repuesto por su código.
     * @param codigo Código del repuesto a eliminar
     * @return true si se eliminó, false si no se encontró
     */
    public boolean eliminar(String codigo) {
        return repuestos.removeIf(repuesto -> repuesto.getCodigo().equals(codigo));
    }
}
