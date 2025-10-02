package com.soporti.app.taskmanager.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Representa una transición de estado en un ticket.
 * Incluye validación y metadata del cambio.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Transicion {
    
    private String idTicket;
    private String estadoOrigen;
    private String estadoDestino;
    private String comentario;
    private String usuario;
    
    /**
     * Valida que la transición tenga los datos mínimos requeridos.
     * 
     * @return true si la transición es válida
     */
    public boolean esValida() {
        return idTicket != null && !idTicket.isEmpty()
                && estadoOrigen != null && !estadoOrigen.isEmpty()
                && estadoDestino != null && !estadoDestino.isEmpty()
                && comentario != null && !comentario.trim().isEmpty();
    }
}
