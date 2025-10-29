package com.soporti.app.taskmanager.controller;

import com.soporti.app.taskmanager.model.Usuario;
import com.soporti.app.taskmanager.service.ServicioUsuario;
import com.soporti.app.taskmanager.service.ServicioTecnico;
import lombok.RequiredArgsConstructor;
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
    public String listar(Model model) {
        model.addAttribute("usuarios", servicioUsuario.listarTodos());
        model.addAttribute("totalActivos", servicioUsuario.contarActivos());
        return "usuarios/listado";
    }
    
    /**
     * Formulario para crear nuevo usuario
     */
    @GetMapping("/crear")
    public String mostrarFormularioCrear(Model model) {
        model.addAttribute("usuario", new Usuario());
        return "usuarios/crear";
    }
    
    /**
     * Procesar creación de usuario
     */
    @PostMapping("/crear")
    public String crear(@Valid @ModelAttribute Usuario usuario,
                       BindingResult result,
                       RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            return "usuarios/crear";
        }
        
        try {
            // TODO: Encriptar contraseña con BCrypt antes de guardar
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
     * Ver perfil del usuario actual (simulado con ID 1 por ahora)
     */
    @GetMapping("/perfil")
    public String verPerfil(Model model) {
        // TODO: Obtener usuario actual desde SecurityContext cuando se implemente autenticación
        Long userId = 1L; // Usuario simulado por ahora
        
        Usuario usuario = servicioUsuario.buscarPorId(userId)
            .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
        
        model.addAttribute("usuario", usuario);
        
        // Si es técnico, cargar información adicional
        if ("TECNICO".equals(usuario.getRol()) || "ADMIN".equals(usuario.getRol())) {
            servicioTecnico.buscarPorUsuarioId(userId).ifPresent(tecnico -> {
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
        // TODO: Obtener usuario actual desde SecurityContext
        Long userId = 1L; // Usuario simulado por ahora
        
        if (result.hasErrors()) {
            redirectAttributes.addFlashAttribute("mensaje", "Error en los datos proporcionados");
            redirectAttributes.addFlashAttribute("tipo", "danger");
            return "redirect:/usuarios/perfil";
        }
        
        try {
            servicioUsuario.actualizar(userId, usuario);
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
        // TODO: Obtener usuario actual desde SecurityContext
        Long userId = 1L; // Usuario simulado por ahora
        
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
            // TODO: Validar passwordActual contra la base de datos cuando se implemente BCrypt
            Usuario usuario = servicioUsuario.buscarPorId(userId)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
            
            // TODO: Encriptar la nueva contraseña con BCrypt
            usuario.setPassword(passwordNuevo);
            servicioUsuario.actualizar(userId, usuario);
            
            redirectAttributes.addFlashAttribute("mensaje", "Contraseña cambiada exitosamente");
            redirectAttributes.addFlashAttribute("tipo", "success");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("mensaje", "Error al cambiar contraseña: " + e.getMessage());
            redirectAttributes.addFlashAttribute("tipo", "danger");
        }
        
        return "redirect:/usuarios/perfil";
    }
}
