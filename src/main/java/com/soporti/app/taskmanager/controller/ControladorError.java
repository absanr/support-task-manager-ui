package com.soporti.app.taskmanager.controller;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.boot.web.servlet.error.ErrorController;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * Controlador personalizado para manejar errores HTTP.
 * Proporciona páginas de error amigables para el usuario.
 */
@Controller
public class ControladorError implements ErrorController {
    
    @RequestMapping("/error")
    public String handleError(HttpServletRequest request, Model model) {
        Object status = request.getAttribute(RequestDispatcher.ERROR_STATUS_CODE);
        Object error = request.getAttribute(RequestDispatcher.ERROR_MESSAGE);
        Object path = request.getAttribute(RequestDispatcher.ERROR_REQUEST_URI);
        
        if (status != null) {
            int statusCode = Integer.parseInt(status.toString());
            
            model.addAttribute("status", statusCode);
            model.addAttribute("error", getErrorMessage(statusCode));
            model.addAttribute("path", path);
            
            // Páginas específicas por código de error
            if (statusCode == HttpStatus.NOT_FOUND.value()) {
                return "error/404";
            } else if (statusCode == HttpStatus.FORBIDDEN.value()) {
                return "error/403";
            } else if (statusCode == HttpStatus.INTERNAL_SERVER_ERROR.value()) {
                return "error/500";
            }
        }
        
        // Página de error genérica
        return "error";
    }
    
    /**
     * Obtiene un mensaje de error amigable según el código HTTP
     */
    private String getErrorMessage(int statusCode) {
        return switch (statusCode) {
            case 400 -> "Solicitud incorrecta";
            case 401 -> "No autorizado";
            case 403 -> "Acceso denegado";
            case 404 -> "Página no encontrada";
            case 405 -> "Método no permitido";
            case 408 -> "Tiempo de espera agotado";
            case 500 -> "Error interno del servidor";
            case 502 -> "Puerta de enlace incorrecta";
            case 503 -> "Servicio no disponible";
            default -> "Error desconocido";
        };
    }
}
