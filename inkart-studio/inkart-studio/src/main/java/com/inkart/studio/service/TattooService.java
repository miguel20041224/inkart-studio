package com.inkart.studio.service;

import com.inkart.studio.exception.ReglaNegocioException;
import com.inkart.studio.model.ItemCarrito;
import com.inkart.studio.model.Servicio;
import com.inkart.studio.model.Tatuador;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class TattooService {

    private final CarritoSession carritoSession;
    private final TatuadorService tatuadorService;
    private final ServicioService servicioService;
    private final CitaService citaService;
    private final DisponibilidadService disponibilidadService;
    private final UsuarioService usuarioService;

    public TattooService(
            CarritoSession carritoSession,
            TatuadorService tatuadorService,
            ServicioService servicioService,
            CitaService citaService,
            DisponibilidadService disponibilidadService,
            UsuarioService usuarioService) {
        this.carritoSession = carritoSession;
        this.tatuadorService = tatuadorService;
        this.servicioService = servicioService;
        this.citaService = citaService;
        this.disponibilidadService = disponibilidadService;
        this.usuarioService = usuarioService;
    }

    private List<ItemCarrito> carrito() {
        return carritoSession.getItems();
    }

    public List<Servicio> getServicios() {
        return servicioService.obtenerTodos();
    }

    public List<Tatuador> getTatuadores() {
        return tatuadorService.obtenerTodos();
    }

    public List<ItemCarrito> getCarrito() {
        return carrito();
    }

    public Optional<Servicio> getServicioPorId(Long id) {
        return servicioService.buscarPorId(id);
    }

    public Optional<Tatuador> getTatuadorPorId(Long id) {
        return tatuadorService.buscarPorId(id);
    }

    public List<LocalDate> getFechasLaborables(int diasMaximos) {
        List<LocalDate> fechas = new ArrayList<>();
        LocalDate d = LocalDate.now();
        int agregados = 0;
        while (agregados < diasMaximos) {
            if (DisponibilidadService.esDiaLaborable(d)) {
                fechas.add(d);
                agregados++;
            }
            d = d.plusDays(1);
        }
        return fechas;
    }

    public List<LocalTime> getHorasInicioCatalogo() {
        List<LocalTime> lista = new ArrayList<>();
        int ventana = (int) Duration.between(DisponibilidadService.HORA_APERTURA, DisponibilidadService.HORA_CIERRE).toMinutes();
        for (int m = 0; m < ventana; m += DisponibilidadService.PASO_MINUTOS_REJILLA) {
            LocalTime t = DisponibilidadService.HORA_APERTURA.plusMinutes(m);
            if (t.isBefore(DisponibilidadService.HORA_CIERRE)) {
                lista.add(t);
            }
        }
        return lista;
    }

    public boolean agregarAlCarrito(Long servicioId, Long tatuadorId, LocalDate fechaCita, LocalTime horaInicio, int cantidad) {
        Optional<Servicio> servicioOpt = getServicioPorId(servicioId);
        Optional<Tatuador> tatuadorOpt = getTatuadorPorId(tatuadorId);
        if (servicioOpt.isEmpty() || tatuadorOpt.isEmpty()) {
            return false;
        }
        Servicio servicio = servicioOpt.get();
        Tatuador tatuador = tatuadorOpt.get();
        try {
            disponibilidadService.validarReservaCompleta(
                tatuador.getId(), servicio, fechaCita, horaInicio, cantidad, null, carrito(), null);
        } catch (ReglaNegocioException ex) {
            return false;
        }
        carrito().add(new ItemCarrito(servicio, cantidad, tatuador, fechaCita, horaInicio));
        return true;
    }

    public void eliminarDelCarrito(int index) {
        List<ItemCarrito> c = carrito();
        if (index < 0 || index >= c.size()) {
            return;
        }
        c.remove(index);
    }

    public void editarCantidad(int index, int cantidad) {
        List<ItemCarrito> scopia = carrito();
        if (index < 0 || index >= scopia.size() || cantidad < 1) {
            return;
        }
        ItemCarrito item = scopia.get(index);
        Servicio servicio = item.getServicio();
        Tatuador tatuador = item.getTatuador();
        try {
            disponibilidadService.validarReservaCompleta(
                tatuador.getId(),
                servicio,
                item.getFechaCita(),
                item.getHoraInicio(),
                cantidad,
                null,
                scopia,
                index);
        } catch (ReglaNegocioException ex) {
            throw new ReglaNegocioException(
                "No se puede dejar esa cantidad: excede la jornada o choca con otras reservas. " + ex.getMessage());
        }
        item.setCantidad(cantidad);
    }

    public int getTotal() {
        return carrito().stream().mapToInt(ItemCarrito::getSubtotal).sum();
    }

    public String getTotalFormateado() {
        return String.format("$%,d", getTotal()).replace(",", ".");
    }

    public int getMaxCantidadCatalogo(Long servicioId) {
        int ventana = (int) Duration.between(DisponibilidadService.HORA_APERTURA, DisponibilidadService.HORA_CIERRE).toMinutes();
        return getServicioPorId(servicioId)
            .map(s -> Math.max(1, ventana / Math.max(1, s.getDuracionMinutos())))
            .orElse(1);
    }

    public void vaciarCarrito() {
        carrito().clear();
    }

    @Transactional
    public List<ItemCarrito> confirmarReserva() {
        List<ItemCarrito> copia = new ArrayList<>(carrito());
        for (int i = 0; i < copia.size(); i++) {
            ItemCarrito it = copia.get(i);
            disponibilidadService.validarReservaCompleta(
                it.getTatuador().getId(),
                it.getServicio(),
                it.getFechaCita(),
                it.getHoraInicio(),
                it.getCantidad(),
                null,
                copia,
                i);
        }
        var usuario = usuarioService.obtenerUsuarioAutenticado();
        int totalGeneral = copia.stream().mapToInt(ItemCarrito::getSubtotal).sum();
        for (ItemCarrito it : copia) {
            citaService.guardarDesdeCarrito(it, usuario, totalGeneral);
        }
        carrito().clear();
        return copia;
    }

    public int getTiempoTotalMinutos() {
        return carrito().stream()
            .mapToInt(i -> i.getServicio().duracionTotalMinutos(i.getCantidad()))
            .sum();
    }
}
