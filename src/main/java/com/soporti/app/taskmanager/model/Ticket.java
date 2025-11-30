package com.soporti.app.taskmanager.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

/**
 * Representa un ticket de soporte técnico.
 * Entidad JPA mapeada a la tabla 'tickets' en MySQL.
 */
@Entity
@Table(name = "tickets")
@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class Ticket {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idNumerico; // ID auto-generado por MySQL
    
    @Column(unique = true, nullable = false, length = 20)
    private String id; // ID público "TK-00001" (Se genera automáticamente)
    
    @Column(nullable = false, length = 100)
    @NotBlank(message = "El nombre del cliente es obligatorio")
    @Size(min = 3, max = 100, message = "El nombre debe tener entre 3 y 100 caracteres")
    private String cliente;
    
    @Column(length = 100)
    private String equipo;
    
    @Column(columnDefinition = "TEXT")
    @NotBlank(message = "La descripción es obligatoria")
    private String descripcion;
    
    @Column(nullable = false, length = 50)
    @NotBlank(message = "El estado es obligatorio")
    private String estado;
    
    // Relación con Técnico (futuro uso completo)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tecnico_id")
    private Tecnico tecnico;
    
    // Usuario que creó/reportó el ticket (técnico que lo registra)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "creado_por_id")
    private Usuario creadoPor;
    
    // Usuario cliente dueño del equipo (para tracking del USER)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cliente_usuario_id")
    private Usuario clienteUsuario;
    
    // Campo de compatibilidad para uso actual (se mantendrá hasta migración completa)
    @Column(length = 100)
    private String tecnicoAsignado;
    
    @Column(nullable = false, length = 20)
    @NotBlank(message = "La prioridad es obligatoria")
    private String prioridad;
    
    @Column(length = 50)
    private String categoria;
    
    @ElementCollection
    @CollectionTable(name = "ticket_etiquetas", joinColumns = @JoinColumn(name = "ticket_idNumerico"))
    @Column(name = "etiquetas")
    private List<String> etiquetas = new ArrayList<>();
    
    @Column(nullable = false)
    private boolean bloqueado = false;
    
    @Column(columnDefinition = "TEXT")
    private String motivoBloqueo;
    
    @Column(nullable = false)
    @Min(value = 1, message = "El SLA debe ser al menos 1 hora")
    private int slaHoras = 24;
    
    @Column
    private LocalDate fechaInicio;
    
    @Column
    @Future(message = "La fecha límite debe ser futura")
    private LocalDate fechaLimite;
    
    @Column
    private LocalDate fechaFin;
    
    @Column(nullable = false)
    private double duracionHoras = 0.0;
    
    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @JoinColumn(name = "ticket_id")
    private List<HistorialTicket> historial = new ArrayList<>();
    
    @Column(nullable = false, updatable = false)
    private LocalDateTime fechaCreacion;
    
    @Column
    private LocalDateTime fechaActualizacion;
    
    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @JoinColumn(name = "ticket_id")
    private List<TransicionEstado> historialTransiciones = new ArrayList<>();
    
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
     * Calcula las horas transcurridas desde el inicio hasta ahora (o hasta el fin).
     * @return horas transcurridas
     */
    public double calcularHorasTranscurridas() {
        if (fechaInicio == null) {
            return 0.0;
        }
        
        try {
            LocalDate inicio = fechaInicio;
            LocalDate fin = (fechaFin != null) 
                ? fechaFin 
                : LocalDate.now();
            
            long dias = ChronoUnit.DAYS.between(inicio, fin);
            return Math.round(dias * 24.0 * 10.0) / 10.0;
        } catch (Exception e) {
            return 0.0;
        }
    }
    
    /**
     * Calcula las horas restantes hasta la fecha límite.
     * @return horas restantes (negativo si está vencido)
     */
    public double calcularHorasRestantes() {
        if (fechaLimite == null) {
            return 0.0;
        }
        
        try {
            LocalDate limite = fechaLimite;
            LocalDate ahora = LocalDate.now();
            
            long dias = ChronoUnit.DAYS.between(ahora, limite);
            return Math.round(dias * 24.0 * 10.0) / 10.0;
        } catch (Exception e) {
            return 0.0;
        }
    }
    
    /**
     * Calcula el porcentaje de SLA consumido.
     * @return porcentaje (0-100+)
     */
    public int calcularPorcentajeSLA() {
        if (slaHoras == 0) {
            return 0;
        }
        
        double transcurridas = calcularHorasTranscurridas();
        return (int) Math.round((transcurridas / slaHoras) * 100.0);
    }
    
    /**
     * Determina si el ticket está en riesgo de incumplir el SLA.
     * @return true si le quedan menos del 20% del tiempo SLA
     */
    public boolean estaEnRiesgoSLA() {
        return calcularPorcentajeSLA() >= 80 && !estaFinalizado();
    }
    
    /**
     * Determina si el ticket ha vencido el SLA.
     * @return true si excedió el tiempo límite
     */
    public boolean haVencidoSLA() {
        return calcularHorasRestantes() < 0 && !estaFinalizado();
    }
    
    /**
     * Verifica si el ticket está en un estado final.
     * @return true si está Entregado o Cerrado
     */
    public boolean estaFinalizado() {
        return "Entregado".equals(estado) || "Cerrado".equals(estado);
    }
    
    /**
     * Obtiene el tiempo de resolución en formato legible.
     * @return texto con el tiempo (ej: "2.5 días")
     */
    public String obtenerTiempoResolucionLegible() {
        if (duracionHoras == 0.0) {
            return "-";
        }
        
        double dias = duracionHoras / 24.0;
        if (dias < 1.0) {
            return String.format("%.1f horas", duracionHoras);
        }
        return String.format("%.1f días", dias);
    }
    
    /**
     * Obtiene el estado del SLA como texto.
     * @return "En tiempo", "En riesgo" o "Vencido"
     */
    public String obtenerEstadoSLA() {
        if (estaFinalizado()) {
            return haVencidoSLA() ? "Finalizado con retraso" : "Finalizado a tiempo";
        }
        if (haVencidoSLA()) {
            return "Vencido";
        }
        if (estaEnRiesgoSLA()) {
            return "En riesgo";
        }
        return "En tiempo";
    }
    
    /**
     * Obtiene la clase CSS para el badge de estado SLA.
     * @return nombre de clase CSS
     */
    public String obtenerClaseSLA() {
        if (estaFinalizado()) {
            return haVencidoSLA() ? "bg-warning" : "bg-success";
        }
        if (haVencidoSLA()) {
            return "bg-danger";
        }
        if (estaEnRiesgoSLA()) {
            return "bg-warning";
        }
        return "bg-success";
    }
    
    /**
     * Obtiene la fecha de creación formateada.
     * @return fecha en formato dd/MM/yyyy HH:mm o "-" si no existe
     */
    public String obtenerFechaCreacionFormateada() {
        if (fechaCreacion == null) {
            return "-";
        }
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
        return fechaCreacion.format(formatter);
    }
    
    /**
     * Verifica si el ticket tiene transiciones registradas.
     * @return true si hay al menos una transición
     */
    public boolean tieneTransiciones() {
        return historialTransiciones != null && !historialTransiciones.isEmpty();
    }
}
