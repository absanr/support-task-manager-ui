package com.soporti.app.taskmanager.controller;

import com.soporti.app.taskmanager.model.Repuesto;
import com.soporti.app.taskmanager.service.ServicioRepuesto;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Controlador para la gestión del inventario de repuestos.
 */
@Controller
@RequestMapping("/inventario")
public class ControladorInventario {
    
    private final ServicioRepuesto servicioRepuesto;
    
    public ControladorInventario(ServicioRepuesto servicioRepuesto) {
        this.servicioRepuesto = servicioRepuesto;
    }
    
    /**
     * Muestra la lista completa de repuestos del inventario.
     */
    @GetMapping
    public String listarInventario(Model model) {
        model.addAttribute("repuestos", servicioRepuesto.obtenerTodos());
        return "inventario/listado";
    }
    
    /**
     * Muestra el detalle de un repuesto específico.
     */
    @GetMapping("/{codigo}")
    public String verRepuesto(@PathVariable String codigo, Model model) {
        return servicioRepuesto.obtenerPorCodigo(codigo)
                .map(repuesto -> {
                    model.addAttribute("repuesto", repuesto);
                    return "inventario/detalle";
                })
                .orElse("redirect:/inventario");
    }
    
    /**
     * Muestra el formulario para crear un nuevo repuesto.
     */
    @GetMapping("/crear")
    @PreAuthorize("hasRole('ADMIN')")
    public String mostrarFormularioCrear(Model model) {
        model.addAttribute("repuesto", new Repuesto());
        return "inventario/crear";
    }
    
    /**
     * Procesa la creación de un nuevo repuesto.
     */
    @PostMapping("/crear")
    @PreAuthorize("hasRole('ADMIN')")
    public String crearRepuesto(@ModelAttribute Repuesto repuesto, RedirectAttributes redirectAttributes) {
        try {
            servicioRepuesto.crear(repuesto);
            redirectAttributes.addFlashAttribute("mensaje", "Repuesto creado exitosamente");
            redirectAttributes.addFlashAttribute("tipoMensaje", "success");
            return "redirect:/inventario/" + repuesto.getCodigo();
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("mensaje", "Error al crear el repuesto: " + e.getMessage());
            redirectAttributes.addFlashAttribute("tipoMensaje", "danger");
            return "redirect:/inventario/crear";
        }
    }
    
    /**
     * Muestra el formulario para editar un repuesto existente.
     */
    @GetMapping("/{codigo}/editar")
    @PreAuthorize("hasRole('ADMIN')")
    public String mostrarFormularioEditar(@PathVariable String codigo, Model model, RedirectAttributes redirectAttributes) {
        return servicioRepuesto.obtenerPorCodigo(codigo)
                .map(repuesto -> {
                    model.addAttribute("repuesto", repuesto);
                    return "inventario/editar";
                })
                .orElseGet(() -> {
                    redirectAttributes.addFlashAttribute("mensaje", "Repuesto no encontrado");
                    redirectAttributes.addFlashAttribute("tipoMensaje", "warning");
                    return "redirect:/inventario";
                });
    }
    
    /**
     * Procesa la actualización de un repuesto.
     */
    @PostMapping("/{codigo}/editar")
    @PreAuthorize("hasRole('ADMIN')")
    public String actualizarRepuesto(@PathVariable String codigo, @ModelAttribute Repuesto repuesto,
                                    RedirectAttributes redirectAttributes) {
        try {
            repuesto.setCodigo(codigo);
            servicioRepuesto.actualizar(repuesto);
            redirectAttributes.addFlashAttribute("mensaje", "Repuesto actualizado exitosamente");
            redirectAttributes.addFlashAttribute("tipoMensaje", "success");
            return "redirect:/inventario/" + codigo;
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("mensaje", "Error al actualizar el repuesto: " + e.getMessage());
            redirectAttributes.addFlashAttribute("tipoMensaje", "danger");
            return "redirect:/inventario/" + codigo + "/editar";
        }
    }
    
    /**
     * Elimina un repuesto.
     */
    @PostMapping("/{codigo}/eliminar")
    @PreAuthorize("hasRole('ADMIN')")
    public String eliminarRepuesto(@PathVariable String codigo, RedirectAttributes redirectAttributes) {
        try {
            boolean eliminado = servicioRepuesto.eliminar(codigo);
            if (eliminado) {
                redirectAttributes.addFlashAttribute("mensaje", "Repuesto eliminado exitosamente");
                redirectAttributes.addFlashAttribute("tipoMensaje", "success");
            } else {
                redirectAttributes.addFlashAttribute("mensaje", "No se pudo eliminar el repuesto");
                redirectAttributes.addFlashAttribute("tipoMensaje", "warning");
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("mensaje", "Error al eliminar el repuesto: " + e.getMessage());
            redirectAttributes.addFlashAttribute("tipoMensaje", "danger");
        }
        return "redirect:/inventario";
    }
}
