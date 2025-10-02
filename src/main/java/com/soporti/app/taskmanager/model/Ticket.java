package com.soporti.app.taskmanager.model;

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
 * Incluye métodos para cálculo de tiempos y gestión de SLA.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Ticket {
    
    private String id;
    private String cliente;
    private String equipo;
    private String descripcion;
    private String estado;
    private String tecnicoAsignado;
    private String prioridad;
    private String categoria;
    private List<String> etiquetas = new ArrayList<>();
    private boolean bloqueado;
    private String motivoBloqueo;
    private int slaHoras;
    private String fechaInicio;
    private String fechaLimite;
    private String fechaFin;
    private double duracionHoras;
    private List<HistorialTicket> historial = new ArrayList<>();
    
    // Campos para trazabilidad
    private LocalDateTime fechaCreacion;
    private List<TransicionEstado> historialTransiciones = new ArrayList<>();
    
    /**
     * Calcula las horas transcurridas desde el inicio hasta ahora (o hasta el fin).
     * @return horas transcurridas
     */
    public double calcularHorasTranscurridas() {
        if (fechaInicio == null || fechaInicio.isEmpty()) {
            return 0.0;
        }
        
        try {
            LocalDate inicio = LocalDate.parse(fechaInicio);
            LocalDate fin = (fechaFin != null && !fechaFin.isEmpty()) 
                ? LocalDate.parse(fechaFin) 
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
        if (fechaLimite == null || fechaLimite.isEmpty()) {
            return 0.0;
        }
        
        try {
            LocalDate limite = LocalDate.parse(fechaLimite);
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
