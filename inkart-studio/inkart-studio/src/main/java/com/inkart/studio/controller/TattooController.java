package com.inkart.studio.controller;

import com.inkart.studio.service.DisponibilidadService;
import com.inkart.studio.service.TattooService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Controller
public class TattooController {

    private final TattooService tattooService;
    private final DisponibilidadService disponibilidadService;

    public TattooController(TattooService tattooService, DisponibilidadService disponibilidadService) {
        this.tattooService = tattooService;
        this.disponibilidadService = disponibilidadService;
    }

    @GetMapping("/")
    public String inicio(Model model) {
        model.addAttribute("servicios", tattooService.getServicios());
        model.addAttribute("tatuadores", tattooService.getTatuadores());
        model.addAttribute("fechasLaborables", tattooService.getFechasLaborables(30));
        model.addAttribute("horasInicio", tattooService.getHorasInicioCatalogo());
        model.addAttribute("totalItems", tattooService.getCarrito().size());
        model.addAttribute("tattooService", tattooService);
        return "index";
    }

    @GetMapping("/disponibilidad")
    @ResponseBody
    public List<LocalTime> disponibilidad(
            @RequestParam Long tatuadorId,
            @RequestParam Long servicioId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha,
            @RequestParam(defaultValue = "1") int cantidad) {
        return tattooService.getServicioPorId(servicioId)
            .map(servicio -> disponibilidadService.calcularIniciosPosibles(
                tatuadorId, servicio, fecha, cantidad, tattooService.getCarrito(), null))
            .orElse(List.of());
    }

    @PostMapping("/carrito/agregar")
    public String agregarAlCarrito(
            @RequestParam Long servicioId,
            @RequestParam Long tatuadorId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaCita,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.TIME) LocalTime horaInicio,
            @RequestParam(defaultValue = "1") int cantidad,
            RedirectAttributes redirectAttributes) {
        boolean ok = tattooService.agregarAlCarrito(servicioId, tatuadorId, fechaCita, horaInicio, cantidad);
        if (ok) {
            redirectAttributes.addFlashAttribute("mensaje", "Servicio agregado al carrito correctamente.");
        } else {
            redirectAttributes.addFlashAttribute("error",
                "No se pudo agregar: el horario no es válido, está fuera de la jornada (lunes a viernes 08:00–18:00), o el tatuador ya está ocupado en ese intervalo.");
        }
        return "redirect:/";
    }

    @GetMapping("/carrito")
    public String verCarrito(Model model) {
        model.addAttribute("items", tattooService.getCarrito());
        model.addAttribute("total", tattooService.getTotalFormateado());
        model.addAttribute("totalItems", tattooService.getCarrito().size());
        return "carrito";
    }

    @PostMapping("/carrito/eliminar")
    public String eliminarDelCarrito(@RequestParam int index) {
        tattooService.eliminarDelCarrito(index);
        return "redirect:/carrito";
    }

    @PostMapping("/carrito/editar")
    public String editarCantidad(
            @RequestParam int index,
            @RequestParam int cantidad,
            RedirectAttributes redirectAttributes) {
        try {
            tattooService.editarCantidad(index, cantidad);
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/carrito";
    }

    @GetMapping("/reserva")
    public String verReserva(Model model) {
        if (tattooService.getCarrito().isEmpty()) {
            return "redirect:/";
        }
        model.addAttribute("items", tattooService.getCarrito());
        model.addAttribute("total", tattooService.getTotalFormateado());
        model.addAttribute("tiempoTotal", tattooService.getTiempoTotalMinutos());
        return "reserva";
    }

    @PostMapping("/reserva/confirmar")
    public String confirmarReserva(RedirectAttributes redirectAttributes) {
        try {
            var items = tattooService.confirmarReserva();
            int total = items.stream().mapToInt(com.inkart.studio.model.ItemCarrito::getSubtotal).sum();
            int tiempoTotal = items.stream()
                .mapToInt(i -> i.getServicio().duracionTotalMinutos(i.getCantidad()))
                .sum();
            redirectAttributes.addFlashAttribute("itemsConfirmados", items);
            redirectAttributes.addFlashAttribute("totalConfirmado", String.format("$%,d", total).replace(",", "."));
            redirectAttributes.addFlashAttribute("tiempoTotalConfirmado", tiempoTotal);
            return "redirect:/reserva/confirmada";
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
            return "redirect:/carrito";
        }
    }

    @GetMapping("/reserva/confirmada")
    public String reservaConfirmada(Model model) {
        if (!model.containsAttribute("itemsConfirmados")) {
            return "redirect:/";
        }
        return "confirmacion";
    }
}
