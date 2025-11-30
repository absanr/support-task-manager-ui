package com.soporti.app.taskmanager.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Representa un registro de cambio en el historial de un ticket.
 * Entidad JPA mapeada a la tabla 'historial_ticket' en MySQL.
 */
@Entity
@Table(name = "historial_ticket")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class HistorialTicket {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column
    private LocalDateTime marcaTiempo; // Timestamp del cambio
    
    @Column
    private LocalDateTime fechaHora; // Timestamp de MySQL (campo duplicado legacy)
    
    @Column(length = 50)
    private String estadoAnterior;
    
    @Column(length = 50)
    private String estadoNuevo;
    
    @Column(length = 100)
    private String usuario;
    
    @Column(columnDefinition = "TEXT")
    private String nota;
    
    @PrePersist
    protected void onCreate() {
        LocalDateTime ahora = LocalDateTime.now();
        if (marcaTiempo == null) {
            marcaTiempo = ahora;
        }
        if (fechaHora == null) {
            fechaHora = ahora;
        }
    }
}
