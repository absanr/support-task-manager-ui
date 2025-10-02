package com.soporti.app.taskmanager.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

/**
 * Representa el flujo de trabajo (workflow) de estados de tickets.
 * Define los estados posibles y las transiciones válidas entre ellos.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Workflow {
    
    private List<String> estados;
    private Map<String, List<String>> transiciones;
    
    /**
     * Verifica si una transición de estado es válida.
     * 
     * @param estadoActual Estado origen
     * @param estadoNuevo Estado destino
     * @return true si la transición es válida
     */
    public boolean esTransicionValida(String estadoActual, String estadoNuevo) {
        if (estadoActual == null || estadoNuevo == null) {
            return false;
        }
        
        List<String> transicionesPermitidas = transiciones.get(estadoActual);
        return transicionesPermitidas != null && transicionesPermitidas.contains(estadoNuevo);
    }
    
    /**
     * Obtiene los estados a los que se puede transicionar desde el estado actual.
     * 
     * @param estadoActual Estado actual del ticket
     * @return Lista de estados permitidos
     */
    public List<String> obtenerTransicionesPosibles(String estadoActual) {
        return transiciones.getOrDefault(estadoActual, List.of());
    }
    
    /**
     * Verifica si un estado es final (no tiene transiciones salientes).
     * 
     * @param estado Estado a verificar
     * @return true si es un estado final
     */
    public boolean esEstadoFinal(String estado) {
        List<String> transiciones = this.transiciones.get(estado);
        return transiciones == null || transiciones.isEmpty();
    }
}
