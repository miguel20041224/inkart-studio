package com.inkart.studio.service;

import com.inkart.studio.model.Cita;
import com.inkart.studio.model.ItemCarrito;
import com.inkart.studio.model.Servicio;
import com.inkart.studio.model.Tatuador;
import com.inkart.studio.model.Usuario;
import com.inkart.studio.repository.CitaRepository;
import com.inkart.studio.repository.ServicioRepository;
import com.inkart.studio.repository.TatuadorRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Service
public class CitaService {

    private final CitaRepository repositorio;
    private final TatuadorRepository tatuadorRepository;
    private final ServicioRepository servicioRepository;
    private final DisponibilidadService disponibilidadService;

    public CitaService(
            CitaRepository repositorio,
            TatuadorRepository tatuadorRepository,
            ServicioRepository servicioRepository,
            DisponibilidadService disponibilidadService) {
        this.repositorio = repositorio;
        this.tatuadorRepository = tatuadorRepository;
        this.servicioRepository = servicioRepository;
        this.disponibilidadService = disponibilidadService;
    }

    @Transactional(readOnly = true)
    public List<Cita> obtenerTodas() {
        return repositorio.findAllByOrderByFechaAscInicioAsc();
    }

    @Transactional
    public Cita guardarDesdeCarrito(ItemCarrito item, Usuario usuario, int totalGeneral) {
        Tatuador tatuador = tatuadorRepository.findById(item.getTatuador().getId())
            .orElseThrow(() -> new RuntimeException("Tatuador no encontrado"));
        Servicio servicio = servicioRepository.findById(item.getServicio().getId())
            .orElseThrow(() -> new RuntimeException("Servicio no encontrado"));

        LocalDate fecha = item.getFechaCita();
        LocalTime ini = item.getHoraInicio();
        int tiempoEstimado = servicio.duracionTotalMinutos(item.getCantidad());
        LocalTime finH = disponibilidadService.finExclusivoHora(fecha, ini, tiempoEstimado);

        disponibilidadService.validarReservaCompleta(
            tatuador.getId(), servicio, fecha, ini, item.getCantidad(), null, List.of(), null);

        int subtotal = item.getSubtotal();
        Cita cita = new Cita(
            tatuador,
            servicio,
            usuario,
            fecha,
            ini,
            finH,
            tiempoEstimado,
            item.getCantidad(),
            subtotal,
            totalGeneral
        );
        return repositorio.save(cita);
    }
}
