package com.inkart.studio.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * Intervalo [inicio, finExclusivo) en un mismo día de trabajo.
 */
public record IntervaloAgenda(LocalDateTime inicio, LocalDateTime finExclusivo) {

    public static IntervaloAgenda mismoDia(LocalDate fecha, LocalTime ini, LocalTime finEx) {
        return new IntervaloAgenda(fecha.atTime(ini), fecha.atTime(finEx));
    }

    public boolean solapa(IntervaloAgenda otro) {
        return inicio.isBefore(otro.finExclusivo()) && finExclusivo.isAfter(otro.inicio());
    }
}
