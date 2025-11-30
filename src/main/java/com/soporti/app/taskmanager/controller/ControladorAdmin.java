package com.soporti.app.taskmanager.controller;

import com.soporti.app.taskmanager.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * Controlador para las páginas de administración.
 * Solo accesible para usuarios con rol ADMIN.
 */
@Controller
@RequestMapping("/admin")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class ControladorAdmin {

    private final UsuarioRepository usuarioRepository;

    /**
     * Página de Roles y Permisos
     */
    @GetMapping("/roles")
    public String rolesYPermisos(Model model) {
        // Contar usuarios por rol
        long usuariosAdmin = usuarioRepository.countByRol("ADMIN");
        long usuariosTecnico = usuarioRepository.countByRol("TECNICO");
        long usuariosUser = usuarioRepository.countByRol("USER");
        
        model.addAttribute("usuariosAdmin", usuariosAdmin);
        model.addAttribute("usuariosTecnico", usuariosTecnico);
        model.addAttribute("usuariosUser", usuariosUser);
        model.addAttribute("titulo", "Roles y Permisos");
        model.addAttribute("seccionActiva", "usuarios");
        
        return "admin/roles";
    }
    
    /**
     * Página de Logs del Sistema (placeholder)
     */
    @GetMapping("/logs")
    public String logsDelSistema(Model model) {
        model.addAttribute("titulo", "Logs del Sistema");
        model.addAttribute("seccionActiva", "usuarios");
        return "admin/logs";
    }
}
