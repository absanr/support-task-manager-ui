package com.soporti.app.taskmanager.controller;

import com.soporti.app.taskmanager.model.Tecnico;
import com.soporti.app.taskmanager.service.ServicioTecnico;
import com.soporti.app.taskmanager.service.ServicioUsuario;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.validation.Valid;

/**
 * Controlador para gestionar técnicos
 */
@Controller
@RequestMapping("/tecnicos")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('ADMIN', 'TECNICO')")
public class ControladorTecnico {
    
    private final ServicioTecnico servicioTecnico;
    private final ServicioUsuario servicioUsuario;
    
    /**
     * Listar todos los técnicos
     */
    @GetMapping
    public String listar(Model model) {
        model.addAttribute("tecnicos", servicioTecnico.listarTodos());
        model.addAttribute("totalActivos", servicioTecnico.contarActivos());
        model.addAttribute("tecnicosConCapacidad", servicioTecnico.listarConCapacidad().size());
        return "tecnicos/listado";
    }
    
    /**
     * Formulario para crear nuevo técnico
     */
    @GetMapping("/crear")
    @PreAuthorize("hasRole('ADMIN')")
    public String mostrarFormularioCrear(Model model) {
        model.addAttribute("tecnico", new Tecnico());
        model.addAttribute("usuarios", servicioUsuario.listarActivosPorRol("TECNICO"));
        return "tecnicos/crear";
    }
    
    /**
     * Procesar creación de técnico
     */
    @PostMapping("/crear")
    @PreAuthorize("hasRole('ADMIN')")
    public String crear(@Valid @ModelAttribute Tecnico tecnico,
                       BindingResult result,
                       Model model,
                       RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            model.addAttribute("usuarios", servicioUsuario.listarActivosPorRol("TECNICO"));
            return "tecnicos/crear";
        }
        
        try {
            servicioTecnico.crear(tecnico);
            redirectAttributes.addFlashAttribute("mensaje", "Técnico creado exitosamente");
            redirectAttributes.addFlashAttribute("tipo", "success");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("mensaje", "Error: " + e.getMessage());
            redirectAttributes.addFlashAttribute("tipo", "danger");
        }
        
        return "redirect:/tecnicos";
    }
    
    /**
     * Ver detalle de técnico
     */
    @GetMapping("/{codigo}")
    public String detalle(@PathVariable String codigo, Model model) {
        Tecnico tecnico = servicioTecnico.buscarPorCodigo(codigo)
            .orElseThrow(() -> new RuntimeException("Técnico no encontrado"));
        
        model.addAttribute("tecnico", tecnico);
        return "tecnicos/detalle";
    }
    
    /**
     * Formulario para editar técnico
     */
    @GetMapping("/{codigo}/editar")
    @PreAuthorize("hasRole('ADMIN')")
    public String mostrarFormularioEditar(@PathVariable String codigo, Model model) {
        Tecnico tecnico = servicioTecnico.buscarPorCodigo(codigo)
            .orElseThrow(() -> new RuntimeException("Técnico no encontrado"));
        
        model.addAttribute("tecnico", tecnico);
        model.addAttribute("usuarios", servicioUsuario.listarActivosPorRol("TECNICO"));
        return "tecnicos/editar";
    }
    
    /**
     * Procesar edición de técnico
     */
    @PostMapping("/{codigo}/editar")
    @PreAuthorize("hasRole('ADMIN')")
    public String editar(@PathVariable String codigo,
                        @Valid @ModelAttribute Tecnico tecnico,
                        BindingResult result,
                        Model model,
                        RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            model.addAttribute("usuarios", servicioUsuario.listarActivosPorRol("TECNICO"));
            return "tecnicos/editar";
        }
        
        try {
            servicioTecnico.actualizar(codigo, tecnico);
            redirectAttributes.addFlashAttribute("mensaje", "Técnico actualizado exitosamente");
            redirectAttributes.addFlashAttribute("tipo", "success");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("mensaje", "Error: " + e.getMessage());
            redirectAttributes.addFlashAttribute("tipo", "danger");
        }
        
        return "redirect:/tecnicos";
    }
    
    /**
     * Cambiar estado (activar/desactivar)
     */
    @PostMapping("/cambiar-estado/{codigo}")
    @PreAuthorize("hasRole('ADMIN')")
    public String cambiarEstado(@PathVariable String codigo,
                               @RequestParam boolean activo,
                               RedirectAttributes redirectAttributes) {
        try {
            servicioTecnico.cambiarEstado(codigo, activo);
            String mensaje = activo ? "Técnico activado" : "Técnico desactivado";
            redirectAttributes.addFlashAttribute("mensaje", mensaje);
            redirectAttributes.addFlashAttribute("tipo", "success");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("mensaje", "Error: " + e.getMessage());
            redirectAttributes.addFlashAttribute("tipo", "danger");
        }
        
        return "redirect:/tecnicos";
    }
    
    /**
     * Eliminar técnico
     */
    @PostMapping("/eliminar/{codigo}")
    @PreAuthorize("hasRole('ADMIN')")
    public String eliminar(@PathVariable String codigo, RedirectAttributes redirectAttributes) {
        try {
            servicioTecnico.eliminar(codigo);
            redirectAttributes.addFlashAttribute("mensaje", "Técnico eliminado exitosamente");
            redirectAttributes.addFlashAttribute("tipo", "success");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("mensaje", "Error: " + e.getMessage());
            redirectAttributes.addFlashAttribute("tipo", "danger");
        }
        
        return "redirect:/tecnicos";
    }
}
