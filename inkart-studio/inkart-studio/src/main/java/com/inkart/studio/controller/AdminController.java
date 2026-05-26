package com.inkart.studio.controller;

import com.inkart.studio.exception.ReglaNegocioException;
import com.inkart.studio.model.Servicio;
import com.inkart.studio.service.ServicioService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final ServicioService servicioService;

    public AdminController(ServicioService servicioService) {
        this.servicioService = servicioService;
    }

    @GetMapping
    public String panel() {
        return "redirect:/admin/servicios";
    }

    @GetMapping("/servicios")
    public String listar(Model model) {
        model.addAttribute("servicios", servicioService.obtenerTodos());
        return "admin/servicios";
    }

    @GetMapping("/servicios/nuevo")
    public String nuevo(Model model) {
        model.addAttribute("servicio", new Servicio());
        model.addAttribute("tituloFormulario", "Registrar servicio");
        return "admin/form-servicio";
    }

    @GetMapping("/servicios/{id}/editar")
    public String editar(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        return servicioService.buscarPorId(id)
            .map(s -> {
                model.addAttribute("servicio", s);
                model.addAttribute("tituloFormulario", "Editar servicio");
                return "admin/form-servicio";
            })
            .orElseGet(() -> {
                redirectAttributes.addFlashAttribute("error", "Servicio no encontrado.");
                return "redirect:/admin/servicios";
            });
    }

    @PostMapping("/servicios/guardar")
    public String guardar(
            @RequestParam(required = false) Long id,
            @RequestParam String nombre,
            @RequestParam int precio,
            @RequestParam int duracionMinutos,
            @RequestParam String tipo,
            @RequestParam String imagenUrl,
            RedirectAttributes redirectAttributes) {
        if (nombre.isBlank() || tipo.isBlank() || imagenUrl.isBlank()) {
            redirectAttributes.addFlashAttribute("error", "Complete todos los campos obligatorios.");
            return id != null ? "redirect:/admin/servicios/" + id + "/editar" : "redirect:/admin/servicios/nuevo";
        }
        if (precio <= 0 || duracionMinutos <= 0) {
            redirectAttributes.addFlashAttribute("error", "Precio y tiempo estimado deben ser mayores a cero.");
            return id != null ? "redirect:/admin/servicios/" + id + "/editar" : "redirect:/admin/servicios/nuevo";
        }

        Servicio servicio = id != null
            ? servicioService.buscarPorId(id).orElse(new Servicio())
            : new Servicio();
        servicio.setNombre(nombre.trim());
        servicio.setPrecio(precio);
        servicio.setDuracionMinutos(duracionMinutos);
        servicio.setTipo(tipo.trim());
        servicio.setImagenUrl(imagenUrl.trim());
        servicioService.guardar(servicio);
        redirectAttributes.addFlashAttribute("mensaje", "Servicio guardado correctamente.");
        return "redirect:/admin/servicios";
    }

    @PostMapping("/servicios/{id}/eliminar")
    public String eliminar(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            servicioService.eliminarPorId(id);
            redirectAttributes.addFlashAttribute("mensaje", "Servicio eliminado.");
        } catch (ReglaNegocioException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/admin/servicios";
    }
}
