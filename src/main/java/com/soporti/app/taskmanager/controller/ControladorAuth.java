package com.soporti.app.taskmanager.controller;

import com.soporti.app.taskmanager.dto.RegistroDTO;
import com.soporti.app.taskmanager.model.Usuario;
import com.soporti.app.taskmanager.repository.UsuarioRepository;
import com.soporti.app.taskmanager.security.CustomUserDetails;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Controlador para autenticación web (Login, Registro, Logout).
 * Maneja las vistas de Thymeleaf para la autenticación basada en sesiones.
 */
@Controller
@RequiredArgsConstructor
@Slf4j
public class ControladorAuth {
    
    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    
    /**
     * Página de login
     */
    @GetMapping("/login")
    public String mostrarLogin(
            @RequestParam(value = "error", required = false) String error,
            @RequestParam(value = "logout", required = false) String logout,
            @RequestParam(value = "registro", required = false) String registro,
            Model model) {
        
        // Si ya está autenticado, redirigir al inicio
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated() && 
            !(auth.getPrincipal() instanceof String && auth.getPrincipal().equals("anonymousUser"))) {
            return "redirect:/";
        }
        
        if (error != null) {
            model.addAttribute("error", "Usuario o contraseña incorrectos");
        }
        
        if (logout != null) {
            model.addAttribute("mensaje", "Has cerrado sesión correctamente");
        }
        
        if (registro != null) {
            model.addAttribute("exito", "¡Registro exitoso! Ahora puedes iniciar sesión");
        }
        
        model.addAttribute("titulo", "Iniciar Sesión");
        return "auth/login";
    }
    
    /**
     * Página de registro
     */
    @GetMapping("/registro")
    public String mostrarRegistro(Model model) {
        // Si ya está autenticado, redirigir al inicio
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated() && 
            !(auth.getPrincipal() instanceof String && auth.getPrincipal().equals("anonymousUser"))) {
            return "redirect:/";
        }
        
        model.addAttribute("registroDTO", new RegistroDTO());
        model.addAttribute("titulo", "Registro");
        return "auth/registro";
    }
    
    /**
     * Procesar registro de nuevo usuario
     */
    @PostMapping("/registro")
    public String procesarRegistro(
            @Valid @ModelAttribute("registroDTO") RegistroDTO registroDTO,
            BindingResult result,
            RedirectAttributes redirectAttributes,
            Model model) {
        
        // Validar errores de formulario
        if (result.hasErrors()) {
            model.addAttribute("titulo", "Registro");
            return "auth/registro";
        }
        
        // Verificar si el username ya existe
        if (usuarioRepository.existsByUsername(registroDTO.getUsername())) {
            result.rejectValue("username", "error.username", "El nombre de usuario ya está en uso");
            model.addAttribute("titulo", "Registro");
            return "auth/registro";
        }
        
        // Verificar si el email ya existe
        if (usuarioRepository.existsByEmail(registroDTO.getEmail())) {
            result.rejectValue("email", "error.email", "El email ya está registrado");
            model.addAttribute("titulo", "Registro");
            return "auth/registro";
        }
        
        // Verificar que las contraseñas coincidan
        if (!registroDTO.getPassword().equals(registroDTO.getConfirmarPassword())) {
            result.rejectValue("confirmarPassword", "error.password", "Las contraseñas no coinciden");
            model.addAttribute("titulo", "Registro");
            return "auth/registro";
        }
        
        try {
            // Crear nuevo usuario
            Usuario nuevoUsuario = new Usuario();
            nuevoUsuario.setUsername(registroDTO.getUsername());
            nuevoUsuario.setEmail(registroDTO.getEmail());
            nuevoUsuario.setPassword(passwordEncoder.encode(registroDTO.getPassword()));
            nuevoUsuario.setNombreCompleto(registroDTO.getNombreCompleto());
            nuevoUsuario.setRol("USER"); // Rol por defecto
            nuevoUsuario.setActivo(true);
            nuevoUsuario.setCuentaBloqueada(false);
            
            usuarioRepository.save(nuevoUsuario);
            
            log.info("Nuevo usuario registrado: {}", nuevoUsuario.getUsername());
            redirectAttributes.addFlashAttribute("exito", "¡Registro exitoso! Ahora puedes iniciar sesión");
            
            return "redirect:/login?registro=true";
            
        } catch (Exception e) {
            log.error("Error al registrar usuario: {}", e.getMessage());
            model.addAttribute("error", "Error al procesar el registro. Intenta nuevamente.");
            model.addAttribute("titulo", "Registro");
            return "auth/registro";
        }
    }
    
    /**
     * Página de error de acceso denegado
     */
    @GetMapping("/error/403")
    public String accesoDenegado(Model model) {
        model.addAttribute("titulo", "Acceso Denegado");
        return "error/403";
    }
    
    /**
     * Página de recuperación de contraseña (placeholder)
     */
    @GetMapping("/recuperar-password")
    public String recuperarPassword(Model model) {
        model.addAttribute("titulo", "Recuperar Contraseña");
        return "auth/recuperar-password";
    }
}
