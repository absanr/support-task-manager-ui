package com.soporti.app.taskmanager.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Representa un técnico de soporte.
 * Preparado para futuras implementaciones de autenticación y roles.
 */
@Entity
@Table(name = "tecnicos")
@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class Tecnico {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(unique = true, nullable = false, length = 20)
    @Pattern(regexp = "TEC-\\d{3}", message = "El código debe tener el formato TEC-XXX")
    private String codigo; // TEC-001, TEC-002, etc. (Se genera automáticamente)
    
    @Column(nullable = false, length = 100)
    @NotBlank(message = "El nombre es obligatorio")
    @Size(min = 3, max = 100, message = "El nombre debe tener entre 3 y 100 caracteres")
    private String nombre;
    
    @Column(unique = true, nullable = false, length = 100)
    @NotBlank(message = "El email es obligatorio")
    @Email(message = "Debe ser un email válido")
    private String email;
    
    @Column(length = 20)
    @Pattern(regexp = "^\\+?[0-9]{7,15}$", message = "Teléfono inválido")
    private String telefono;
    
    @Column(length = 50)
    private String especialidad; // Hardware, Software, Redes, etc.
    
    // Relación uno a uno con Usuario (un técnico tiene un usuario para autenticación)
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_id", unique = true)
    @JsonIgnore
    private Usuario usuario;
    
    // Nivel del técnico (para asignación de tickets según complejidad)
    @Column(length = 50)
    private String nivel; // JUNIOR, SEMI_SENIOR, SENIOR, ESPECIALISTA
    
    @Column(nullable = false)
    private boolean activo = true;
    
    @Column(length = 100)
    private String avatar; // URL o ruta del avatar
    
    @Column(columnDefinition = "TEXT")
    private String notas; // Notas adicionales sobre el técnico
    
    @Column(nullable = false, updatable = false)
    private LocalDateTime fechaRegistro;
    
    @Column(nullable = false)
    private int ticketsAsignados = 0; // Contador de tickets activos
    
    @Column(nullable = false)
    private int ticketsResueltos = 0; // Contador de tickets cerrados
    
    @Column
    private Double promedioResolucion; // Promedio de horas para resolver
    
    @PrePersist
    protected void onCreate() {
        fechaRegistro = LocalDateTime.now();
    }
    
    /**
     * Método de conveniencia para obtener el nombre completo con código
     */
    public String getNombreCompleto() {
        return codigo + " - " + nombre;
    }
    
    /**
     * Verificar si tiene usuario asignado
     */
    public boolean tieneUsuario() {
        return usuario != null;
    }
    
    /**
     * Obtener el username del usuario asociado
     */
    public String getUsername() {
        return (usuario != null) ? usuario.getUsername() : null;
    }
    
    /**
     * Verificar si es técnico senior
     */
    public boolean esSenior() {
        return "SENIOR".equals(nivel) || "ESPECIALISTA".equals(nivel);
    }
    
    /**
     * Verificar si es técnico junior
     */
    public boolean esJunior() {
        return "JUNIOR".equals(nivel);
    }
    
    /**
     * Calcular capacidad disponible (máximo 10 tickets activos)
     */
    public boolean tieneCapacidad() {
        return ticketsAsignados < 10;
    }
}
