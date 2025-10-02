package com.soporti.app.taskmanager.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Representa una transición de estado en el ciclo de vida de un ticket.
 * Registra el cambio de un estado a otro con información contextual.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TransicionEstado {
    
    /**
     * Fecha y hora en que ocurrió la transición.
     */
    private LocalDateTime fecha;
    
    /**
     * Estado desde el cual se hizo la transición.
     */
    private String estadoOrigen;
    
    /**
     * Estado hacia el cual se transicionó.
     */
    private String estadoDestino;
    
    /**
     * Usuario que realizó la transición.
     */
    private String usuario;
    
    /**
     * Comentario opcional sobre la transición.
     */
    private String comentario;
    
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
