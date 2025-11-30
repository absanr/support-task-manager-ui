package com.soporti.app.taskmanager.controller;

import com.soporti.app.taskmanager.model.Usuario;
import com.soporti.app.taskmanager.service.ServicioUsuario;
import com.soporti.app.taskmanager.service.ServicioTecnico;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.validation.Valid;

/**
 * Controlador para gestionar usuarios del sistema
 */
@Controller
@RequestMapping("/usuarios")
@RequiredArgsConstructor
public class ControladorUsuario {
    
    private final ServicioUsuario servicioUsuario;
    private final ServicioTecnico servicioTecnico;
    
    /**
     * Listar todos los usuarios
     */
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public String listar(Model model) {
        model.addAttribute("usuarios", servicioUsuario.listarTodos());
        model.addAttribute("totalActivos", servicioUsuario.contarActivos());
        return "usuarios/listado";
    }
    
    /**
     * Formulario para crear nuevo usuario
     */
    @GetMapping("/crear")
    @PreAuthorize("hasRole('ADMIN')")
    public String mostrarFormularioCrear(Model model) {
        model.addAttribute("usuario", new Usuario());
        return "usuarios/crear";
    }
    
    /**
     * Procesar creación de usuario
     */
    @PostMapping("/crear")
    @PreAuthorize("hasRole('ADMIN')")
    public String crear(@Valid @ModelAttribute Usuario usuario,
                       BindingResult result,
                       RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            return "usuarios/crear";
        }
        
        try {
            // La contraseña se encripta automáticamente en el servicio
            servicioUsuario.crear(usuario);
            redirectAttributes.addFlashAttribute("mensaje", "Usuario creado exitosamente");
            redirectAttributes.addFlashAttribute("tipo", "success");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("mensaje", "Error: " + e.getMessage());
            redirectAttributes.addFlashAttribute("tipo", "danger");
        }
        
        return "redirect:/usuarios";
    }
    
    /**
     * Ver detalle de usuario
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public String detalle(@PathVariable Long id, Model model) {
        Usuario usuario = servicioUsuario.buscarPorId(id)
            .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
        
        model.addAttribute("usuario", usuario);
        return "usuarios/detalle";
    }
    
    /**
     * Formulario para editar usuario
     */
    @GetMapping("/{id}/editar")
    @PreAuthorize("hasRole('ADMIN')")
    public String mostrarFormularioEditar(@PathVariable Long id, Model model) {
        Usuario usuario = servicioUsuario.buscarPorId(id)
            .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
        
        model.addAttribute("usuario", usuario);
        return "usuarios/editar";
    }
    
    /**
     * Procesar edición de usuario
     */
    @PostMapping("/{id}/editar")
    @PreAuthorize("hasRole('ADMIN')")
    public String editar(@PathVariable Long id,
                        @Valid @ModelAttribute Usuario usuario,
                        BindingResult result,
                        RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            return "usuarios/editar";
        }
        
        try {
            servicioUsuario.actualizar(id, usuario);
            redirectAttributes.addFlashAttribute("mensaje", "Usuario actualizado exitosamente");
            redirectAttributes.addFlashAttribute("tipo", "success");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("mensaje", "Error: " + e.getMessage());
            redirectAttributes.addFlashAttribute("tipo", "danger");
        }
        
        return "redirect:/usuarios";
    }
    
    /**
     * Cambiar estado (activar/desactivar)
     */
    @PostMapping("/cambiar-estado/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public String cambiarEstado(@PathVariable Long id,
                               @RequestParam boolean activo,
                               RedirectAttributes redirectAttributes) {
        try {
            servicioUsuario.cambiarEstado(id, activo);
            String mensaje = activo ? "Usuario activado" : "Usuario desactivado";
            redirectAttributes.addFlashAttribute("mensaje", mensaje);
            redirectAttributes.addFlashAttribute("tipo", "success");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("mensaje", "Error: " + e.getMessage());
            redirectAttributes.addFlashAttribute("tipo", "danger");
        }
        
        return "redirect:/usuarios";
    }
    
    /**
     * Eliminar usuario
     */
    @PostMapping("/eliminar/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public String eliminar(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            servicioUsuario.eliminar(id);
            redirectAttributes.addFlashAttribute("mensaje", "Usuario eliminado exitosamente");
            redirectAttributes.addFlashAttribute("tipo", "success");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("mensaje", "Error: " + e.getMessage());
            redirectAttributes.addFlashAttribute("tipo", "danger");
        }
        
        return "redirect:/usuarios";
    }
    
    /**
     * Ver perfil del usuario actual
     */
    @GetMapping("/perfil")
    public String verPerfil(Model model) {
        // Obtener usuario actual desde SecurityContext
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth.getName();
        
        Usuario usuario = servicioUsuario.buscarPorUsername(username)
            .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
        
        model.addAttribute("usuario", usuario);
        
        // Si es técnico, cargar información adicional
        if ("TECNICO".equals(usuario.getRol()) || "ADMIN".equals(usuario.getRol())) {
            servicioTecnico.buscarPorUsuarioId(usuario.getId()).ifPresent(tecnico -> {
                model.addAttribute("tecnico", tecnico);
            });
        }
        
        return "perfil";
    }
    
    /**
     * Actualizar información personal del perfil
     */
    @PostMapping("/perfil/actualizar")
    public String actualizarPerfil(@Valid @ModelAttribute Usuario usuario,
                                   BindingResult result,
                                   RedirectAttributes redirectAttributes) {
        // Obtener usuario actual desde SecurityContext
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth.getName();
        
        Usuario usuarioActual = servicioUsuario.buscarPorUsername(username)
            .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
        
        if (result.hasErrors()) {
            redirectAttributes.addFlashAttribute("mensaje", "Error en los datos proporcionados");
            redirectAttributes.addFlashAttribute("tipo", "danger");
            return "redirect:/usuarios/perfil";
        }
        
        try {
            servicioUsuario.actualizar(usuarioActual.getId(), usuario);
            redirectAttributes.addFlashAttribute("mensaje", "Perfil actualizado exitosamente");
            redirectAttributes.addFlashAttribute("tipo", "success");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("mensaje", "Error al actualizar: " + e.getMessage());
            redirectAttributes.addFlashAttribute("tipo", "danger");
        }
        
        return "redirect:/usuarios/perfil";
    }
    
    /**
     * Cambiar contraseña del usuario actual
     */
    @PostMapping("/perfil/cambiar-password")
    public String cambiarPassword(@RequestParam String passwordActual,
                                  @RequestParam String passwordNuevo,
                                  @RequestParam String passwordConfirm,
                                  RedirectAttributes redirectAttributes) {
        // Obtener usuario actual desde SecurityContext
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth.getName();
        
        Usuario usuarioActual = servicioUsuario.buscarPorUsername(username)
            .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
        
        // Validar que las contraseñas coincidan
        if (!passwordNuevo.equals(passwordConfirm)) {
            redirectAttributes.addFlashAttribute("mensaje", "Las contraseñas nuevas no coinciden");
            redirectAttributes.addFlashAttribute("tipo", "danger");
            return "redirect:/usuarios/perfil";
        }
        
        // Validar longitud mínima
        if (passwordNuevo.length() < 6) {
            redirectAttributes.addFlashAttribute("mensaje", "La contraseña debe tener al menos 6 caracteres");
            redirectAttributes.addFlashAttribute("tipo", "danger");
            return "redirect:/usuarios/perfil";
        }
        
        try {
            // Verificar contraseña actual y cambiar a la nueva (se encripta automáticamente)
            boolean cambiado = servicioUsuario.cambiarPasswordConVerificacion(usuarioActual.getId(), passwordActual, passwordNuevo);
            
            if (cambiado) {
                redirectAttributes.addFlashAttribute("mensaje", "Contraseña cambiada exitosamente");
                redirectAttributes.addFlashAttribute("tipo", "success");
            } else {
                redirectAttributes.addFlashAttribute("mensaje", "La contraseña actual es incorrecta");
                redirectAttributes.addFlashAttribute("tipo", "danger");
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("mensaje", "Error al cambiar contraseña: " + e.getMessage());
            redirectAttributes.addFlashAttribute("tipo", "danger");
        }
        
        return "redirect:/usuarios/perfil";
    }
}
