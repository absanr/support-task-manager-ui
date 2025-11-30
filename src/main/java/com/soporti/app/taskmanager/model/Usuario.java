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
 * Representa un usuario del sistema con capacidades de autenticación.
 * Preparado para Spring Security en futuras implementaciones.
 */
@Entity
@Table(name = "usuarios")
@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class Usuario {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(unique = true, nullable = false, length = 50)
    @NotBlank(message = "El username es obligatorio")
    @Size(min = 4, max = 50, message = "El username debe tener entre 4 y 50 caracteres")
    private String username;
    
    @Column(nullable = false, length = 255)
    @NotBlank(message = "La contraseña es obligatoria")
    private String password; // Contraseña encriptada con BCrypt
    
    @Column(unique = true, nullable = false, length = 100)
    @NotBlank(message = "El email es obligatorio")
    @Email(message = "Debe ser un email válido")
    private String email;
    
    @Column(nullable = false, length = 50)
    @NotBlank(message = "El rol es obligatorio")
    private String rol; // ADMIN, TECNICO, SUPERVISOR, USER, etc.
    
    @Column(nullable = false)
    private boolean activo = true;
    
    @Column(nullable = false)
    private boolean cuentaBloqueada = false;
    
    @Column
    private int intentosFallidos = 0; // Para bloqueo por intentos de login
    
    @Column
    private LocalDateTime ultimoAcceso;
    
    @Column
    private LocalDateTime ultimoCambioPassword;
    
    @Column(nullable = false, updatable = false)
    private LocalDateTime fechaCreacion;
    
    @Column
    private LocalDateTime fechaModificacion;
    
    // Relación uno a uno con Técnico (un usuario puede ser un técnico)
    @OneToOne(mappedBy = "usuario", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JsonIgnore
    private Tecnico tecnico;
    
    @Column(length = 100)
    private String nombreCompleto; // Nombre real de la persona
    
    @Column(length = 100)
    private String avatar; // URL o ruta del avatar
    
    @Column
    private String tokenRecuperacion; // Para recuperación de contraseña
    
    @Column
    private LocalDateTime tokenExpiracion;
    
    @PrePersist
    protected void onCreate() {
        fechaCreacion = LocalDateTime.now();
        fechaModificacion = LocalDateTime.now();
        ultimoCambioPassword = LocalDateTime.now();
    }
    
    @PreUpdate
    protected void onUpdate() {
        fechaModificacion = LocalDateTime.now();
    }
    
    /**
     * Verificar si el usuario es administrador
     */
    public boolean esAdmin() {
        return "ADMIN".equals(rol) || "ROLE_ADMIN".equals(rol);
    }
    
    /**
     * Verificar si el usuario es técnico
     */
    public boolean esTecnico() {
        return "TECNICO".equals(rol) || "ROLE_TECNICO".equals(rol) || tecnico != null;
    }
    
    /**
     * Verificar si el usuario es supervisor
     */
    public boolean esSupervisor() {
        return "SUPERVISOR".equals(rol) || "ROLE_SUPERVISOR".equals(rol);
    }
    
    /**
     * Verificar si la cuenta está habilitada para login
     */
    public boolean puedeAcceder() {
        return activo && !cuentaBloqueada;
    }
    
    /**
     * Incrementar intentos fallidos de login
     */
    public void incrementarIntentosFallidos() {
        this.intentosFallidos++;
        if (this.intentosFallidos >= 5) {
            this.cuentaBloqueada = true;
        }
    }
    
    /**
     * Resetear intentos fallidos después de login exitoso
     */
    public void resetearIntentosFallidos() {
        this.intentosFallidos = 0;
        this.cuentaBloqueada = false;
    }
    
    /**
     * Actualizar último acceso
     */
    public void actualizarUltimoAcceso() {
        this.ultimoAcceso = LocalDateTime.now();
    }
}
