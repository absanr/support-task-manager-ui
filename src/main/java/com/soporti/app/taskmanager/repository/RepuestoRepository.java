package com.soporti.app.taskmanager.repository;

import com.soporti.app.taskmanager.model.Repuesto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repositorio Spring Data JPA para la entidad Repuesto.
 * Proporciona operaciones CRUD y consultas personalizadas para gestión de inventario.
 */
@Repository
public interface RepuestoRepository extends JpaRepository<Repuesto, Long> {
    
    /**
     * Busca un repuesto por su código único.
     * @param codigo código del repuesto (ej: "CPU-001", "RAM-042")
     * @return Optional con el repuesto si existe
     */
    Optional<Repuesto> findByCodigo(String codigo);
    
    /**
     * Busca repuestos por categoría.
     * @param categoria categoría del repuesto
     * @return lista de repuestos en esa categoría
     */
    List<Repuesto> findByCategoria(String categoria);
    
    /**
     * Busca repuestos por nombre (búsqueda parcial, case insensitive).
     * @param nombre nombre o parte del nombre
     * @return lista de repuestos que coinciden
     */
    List<Repuesto> findByNombreContainingIgnoreCase(String nombre);
    
    /**
     * Busca repuestos con stock bajo (cantidad disponible menor o igual al stock mínimo).
     * Útil para alertas de reabastecimiento.
     * @return lista de repuestos con stock crítico
     */
    @Query("SELECT r FROM Repuesto r WHERE r.cantidadDisponible <= r.stockMinimo")
    List<Repuesto> findRepuestosConStockBajo();
    
    /**
     * Busca repuestos con cantidad disponible menor o igual a un valor.
     * @param cantidad cantidad límite
     * @return lista de repuestos con stock bajo
     */
    List<Repuesto> findByCantidadDisponibleLessThanEqual(int cantidad);
    
    /**
     * Busca repuestos por ubicación en almacén.
     * @param ubicacion ubicación física del repuesto
     * @return lista de repuestos en esa ubicación
     */
    List<Repuesto> findByUbicacion(String ubicacion);
    
    /**
     * Cuenta repuestos por categoría.
     * @param categoria categoría a contar
     * @return cantidad de repuestos en esa categoría
     */
    long countByCategoria(String categoria);
    
    /**
     * Verifica si existe un repuesto con un código específico.
     * @param codigo código del repuesto
     * @return true si existe
     */
    boolean existsByCodigo(String codigo);
    
    /**
     * Obtiene todas las categorías únicas de repuestos.
     * @return lista de categorías sin duplicados
     */
    @Query("SELECT DISTINCT r.categoria FROM Repuesto r ORDER BY r.categoria")
    List<String> findAllCategorias();
}
