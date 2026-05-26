package com.inkart.studio.service;

import com.inkart.studio.dto.IntervaloAgenda;
import com.inkart.studio.exception.ReglaNegocioException;
import com.inkart.studio.model.Cita;
import com.inkart.studio.model.ItemCarrito;
import com.inkart.studio.model.Servicio;
import com.inkart.studio.repository.CitaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Objects;

@Service
public class DisponibilidadService {

    public static final LocalTime HORA_APERTURA = LocalTime.of(8, 0);
    public static final LocalTime HORA_CIERRE = LocalTime.of(18, 0);
    private static final EnumSet<DayOfWeek> DIAS_LABORABLES =
        EnumSet.of(DayOfWeek.MONDAY, DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY, DayOfWeek.THURSDAY, DayOfWeek.FRIDAY);

    public static final int PASO_MINUTOS_REJILLA = 15;

    private final CitaRepository citaRepository;

    public DisponibilidadService(CitaRepository citaRepository) {
        this.citaRepository = citaRepository;
    }

    public static boolean esDiaLaborable(LocalDate fecha) {
        return DIAS_LABORABLES.contains(fecha.getDayOfWeek());
    }

    public LocalTime finExclusivoHora(LocalDate fecha, LocalTime inicio, int duracionTotalMinutos) {
        LocalDateTime start = LocalDateTime.of(fecha, inicio);
        LocalDateTime end = start.plusMinutes(duracionTotalMinutos);
        if (!end.toLocalDate().equals(fecha)) {
            throw new ReglaNegocioException("La reserva debe completarse el mismo día laborable (no cruza medianoche).");
        }
        return end.toLocalTime();
    }

    public void validarJornada(LocalDate fecha, LocalTime inicio, LocalTime finExclusivo) {
        if (!esDiaLaborable(fecha)) {
            throw new ReglaNegocioException("Solo se reserva de lunes a viernes.");
        }
        if (inicio.isBefore(HORA_APERTURA)) {
            throw new ReglaNegocioException("La hora de inicio no puede ser antes de las 08:00.");
        }
        if (finExclusivo.isAfter(HORA_CIERRE)) {
            throw new ReglaNegocioException(
                "Con esa duración el servicio terminaría después de las 18:00. Elige una hora más temprana o menor cantidad.");
        }
        if (!finExclusivo.isAfter(inicio)) {
            throw new ReglaNegocioException("Duración inválida para la hora elegida.");
        }
    }

    @Transactional(readOnly = true)
    public boolean existeSolapeEnBase(Long tatuadorId, LocalDate fecha, LocalTime inicio, LocalTime finExclusivo, Long excluirCitaId) {
        if (excluirCitaId == null) {
            return citaRepository.existeSolape(tatuadorId, fecha, inicio, finExclusivo);
        }
        return citaRepository.existeSolapeExcluyendo(tatuadorId, fecha, inicio, finExclusivo, excluirCitaId);
    }

    public boolean solapaConCarrito(
            Long tatuadorId,
            IntervaloAgenda candidato,
            List<ItemCarrito> carrito,
            Integer indiceIgnorar) {
        for (int i = 0; i < carrito.size(); i++) {
            if (indiceIgnorar != null && i == indiceIgnorar) {
                continue;
            }
            ItemCarrito item = carrito.get(i);
            if (!Objects.equals(item.getTatuador().getId(), tatuadorId)) {
                continue;
            }
            IntervaloAgenda otro = new IntervaloAgenda(item.getInicio(), item.getFinExclusivo());
            if (candidato.solapa(otro)) {
                return true;
            }
        }
        return false;
    }

    public void asegurarSinSolape(
            Long tatuadorId,
            LocalDate fecha,
            LocalTime inicio,
            LocalTime finExclusivo,
            Long excluirCitaId,
            List<ItemCarrito> carrito,
            Integer indiceIgnorarCarrito) {
        validarJornada(fecha, inicio, finExclusivo);
        if (existeSolapeEnBase(tatuadorId, fecha, inicio, finExclusivo, excluirCitaId)) {
            throw new ReglaNegocioException("El tatuador ya tiene una cita que se cruza con ese horario.");
        }
        IntervaloAgenda candidato = IntervaloAgenda.mismoDia(fecha, inicio, finExclusivo);
        if (solapaConCarrito(tatuadorId, candidato, carrito, indiceIgnorarCarrito)) {
            throw new ReglaNegocioException("Ese horario choca con otra línea de tu carrito para el mismo tatuador.");
        }
    }

    @Transactional(readOnly = true)
    public List<LocalTime> calcularIniciosPosibles(
            Long tatuadorId,
            Servicio servicio,
            LocalDate fecha,
            int cantidad,
            List<ItemCarrito> carritoExtra,
            Integer indiceIgnorarCarrito) {
        int durTotal = servicio.duracionTotalMinutos(cantidad);
        if (durTotal <= 0) {
            return List.of();
        }
        if (!esDiaLaborable(fecha)) {
            return List.of();
        }

        List<IntervaloAgenda> ocupacion = new ArrayList<>();
        for (Cita c : citaRepository.findEnDiaQueCruzanRango(tatuadorId, fecha, HORA_APERTURA, HORA_CIERRE)) {
            ocupacion.add(IntervaloAgenda.mismoDia(c.getFecha(), c.getInicio(), c.getFin()));
        }
        if (carritoExtra != null) {
            for (int i = 0; i < carritoExtra.size(); i++) {
                if (indiceIgnorarCarrito != null && i == indiceIgnorarCarrito) {
                    continue;
                }
                ItemCarrito it = carritoExtra.get(i);
                if (!Objects.equals(it.getTatuador().getId(), tatuadorId)) {
                    continue;
                }
                if (!it.getFechaCita().equals(fecha)) {
                    continue;
                }
                ocupacion.add(new IntervaloAgenda(it.getInicio(), it.getFinExclusivo()));
            }
        }

        List<LocalTime> resultado = new ArrayList<>();
        LocalTime limiteUltimoInicio = HORA_CIERRE.minusMinutes(durTotal);
        if (limiteUltimoInicio.isBefore(HORA_APERTURA)) {
            return List.of();
        }

        for (LocalTime t = HORA_APERTURA;
             !t.isAfter(limiteUltimoInicio);
             t = t.plusMinutes(PASO_MINUTOS_REJILLA)) {

            LocalTime finH;
            try {
                finH = finExclusivoHora(fecha, t, durTotal);
            } catch (ReglaNegocioException ex) {
                continue;
            }
            IntervaloAgenda cand = IntervaloAgenda.mismoDia(fecha, t, finH);
            boolean libre = true;
            for (IntervaloAgenda o : ocupacion) {
                if (cand.solapa(o)) {
                    libre = false;
                    break;
                }
            }
            if (libre) {
                resultado.add(t);
            }
        }
        return resultado;
    }

    public void validarReservaCompleta(
            Long tatuadorId,
            Servicio servicio,
            LocalDate fecha,
            LocalTime horaInicio,
            int cantidad,
            Long excluirCitaId,
            List<ItemCarrito> carrito,
            Integer indiceIgnorarCarrito) {
        int dur = servicio.duracionTotalMinutos(cantidad);
        LocalTime finH = finExclusivoHora(fecha, horaInicio, dur);
        asegurarSinSolape(tatuadorId, fecha, horaInicio, finH, excluirCitaId, carrito, indiceIgnorarCarrito);
    }
}
