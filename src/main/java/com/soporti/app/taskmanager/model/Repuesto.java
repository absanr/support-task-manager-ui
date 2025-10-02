package com.soporti.app.taskmanager.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Representa un repuesto del inventario.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Repuesto {
    
    private String codigo;
    private String nombre;
    private int cantidadDisponible; // Cantidad actual en inventario
    private int stockMinimo; // Stock mínimo antes de reordenar
    private String ubicacion;
    private String categoria; // Ej: "Hardware", "Periféricos", "Cables"
    private Double precioUnitario;
    
    // Constructor de conveniencia para backward compatibility
    public Repuesto(String codigo, String nombre, int stock, String ubicacion) {
        this.codigo = codigo;
        this.nombre = nombre;
        this.cantidadDisponible = stock;
        this.stockMinimo = 3; // Stock mínimo por defecto
        this.ubicacion = ubicacion;
        this.categoria = "General";
        this.precioUnitario = 0.0;
    }
    
    /**
     * Verifica si el repuesto está en stock bajo.
     */
    public boolean esStockBajo() {
        return cantidadDisponible <= stockMinimo;
    }
    
    /**
     * Método para backward compatibility
     */
    public int getStock() {
        return cantidadDisponible;
    }
    
    public void setStock(int stock) {
        this.cantidadDisponible = stock;
    }
}
