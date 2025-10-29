package com.soporti.app.taskmanager.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Representa una transición de estado en el ciclo de vida de un ticket.
 * Registra el cambio de un estado a otro con información contextual.
 * Entidad JPA mapeada a la tabla 'transicion_estado' en MySQL.
 */
@Entity
@Table(name = "transicion_estado")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TransicionEstado {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    /**
     * Fecha y hora en que ocurrió la transición.
     */
    @Column(nullable = false)
    private LocalDateTime fecha;
    
    /**
     * Estado desde el cual se hizo la transición.
     */
    @Column(length = 50)
    private String estadoOrigen;
    
    /**
     * Estado hacia el cual se transicionó.
     */
    @Column(length = 50)
    private String estadoDestino;
    
    /**
     * Usuario que realizó la transición.
     */
    @Column(length = 100)
    private String usuario;
    
    /**
     * Comentario opcional sobre la transición.
     */
    @Column(columnDefinition = "TEXT")
    private String comentario;
    
    @PrePersist
    protected void onCreate() {
        if (fecha == null) {
            fecha = LocalDateTime.now();
        }
    }
    
    /**
     * Obtiene la fecha formateada en formato dd/MM/yyyy HH:mm.
     * @return fecha formateada o "-" si es null
     */
    public String obtenerFechaFormateada() {
        if (fecha == null) {
            return "-";
        }
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
        return fecha.format(formatter);
    }
    
    /**
     * Verifica si la transición tiene un comentario.
     * @return true si el comentario no es null ni vacío
     */
    public boolean tieneComentario() {
        return comentario != null && !comentario.trim().isEmpty();
    }
    
    /**
     * Obtiene un resumen de la transición en texto.
     * @return descripción de la transición
     */
    public String obtenerResumen() {
        return String.format("%s → %s", estadoOrigen, estadoDestino);
    }
}
