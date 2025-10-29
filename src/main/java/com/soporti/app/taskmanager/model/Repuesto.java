package com.soporti.app.taskmanager.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Representa un repuesto del inventario.
 * Entidad JPA mapeada a la tabla 'repuestos' en MySQL.
 */
@Entity
@Table(name = "repuestos")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Repuesto {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(unique = true, nullable = false, length = 20)
    @Pattern(regexp = "^[A-Z]{2,4}-\\d{3,4}$", message = "El código debe seguir el formato XX-000 o XXXX-0000")
    private String codigo; // Se genera automáticamente (REP-001, REP-002, etc.)
    
    @Column(nullable = false, length = 150)
    @NotBlank(message = "El nombre es obligatorio")
    @Size(min = 3, max = 150, message = "El nombre debe tener entre 3 y 150 caracteres")
    private String nombre;
    
    @Column(nullable = false)
    @Min(value = 0, message = "La cantidad no puede ser negativa")
    private int cantidadDisponible;
    
    @Column(nullable = false)
    @Min(value = 1, message = "El stock mínimo debe ser al menos 1")
    private int stockMinimo = 3;
    
    @Column(length = 100)
    private String ubicacion;
    
    @Column(length = 50)
    private String categoria;
    
    @Column
    @DecimalMin(value = "0.0", message = "El precio debe ser mayor o igual a 0")
    private Double precioUnitario = 0.0;
    
    @Column(nullable = false, updatable = false)
    private LocalDateTime fechaCreacion;
    
    @Column
    private LocalDateTime fechaActualizacion;
    
    /**
     * Método ejecutado antes de persistir (INSERT).
     */
    @PrePersist
    protected void onCreate() {
        fechaCreacion = LocalDateTime.now();
        fechaActualizacion = LocalDateTime.now();
    }
    
    /**
     * Método ejecutado antes de actualizar (UPDATE).
     */
    @PreUpdate
    protected void onUpdate() {
        fechaActualizacion = LocalDateTime.now();
    }
    
    /**
     * Constructor de conveniencia para backward compatibility.
     */
    public Repuesto(String codigo, String nombre, int stock, String ubicacion) {
        this.codigo = codigo;
        this.nombre = nombre;
        this.cantidadDisponible = stock;
        this.stockMinimo = 3;
        this.ubicacion = ubicacion;
        this.categoria = "General";
        this.precioUnitario = 0.0;
    }
    
    /**
     * Verifica si el repuesto está en stock bajo.
     * @return true si la cantidad disponible es menor o igual al stock mínimo
     */
    public boolean esStockBajo() {
        return cantidadDisponible <= stockMinimo;
    }
    
    /**
     * Método para backward compatibility con código antiguo.
     * @return cantidad disponible
     */
    public int getStock() {
        return cantidadDisponible;
    }
    
    /**
     * Método para backward compatibility con código antiguo.
     * @param stock nueva cantidad
     */
    public void setStock(int stock) {
        this.cantidadDisponible = stock;
    }
}
