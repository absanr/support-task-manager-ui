package com.soporti.app.taskmanager.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Representa un registro de cambio en el historial de un ticket.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class HistorialTicket {
    
    private String marcaTiempo;
    private String estadoAnterior;
    private String estadoNuevo;
    private String usuario;
    private String nota;
}
