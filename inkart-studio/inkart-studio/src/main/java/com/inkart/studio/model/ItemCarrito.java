package com.inkart.studio.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

public class ItemCarrito {

    private Servicio servicio;
    private int cantidad;
    private Tatuador tatuador;
    private LocalDate fechaCita;
    private LocalTime horaInicio;

    public ItemCarrito() {}

    public ItemCarrito(Servicio servicio, int cantidad, Tatuador tatuador, LocalDate fechaCita, LocalTime horaInicio) {
        this.servicio = servicio;
        this.cantidad = cantidad;
        this.tatuador = tatuador;
        this.fechaCita = fechaCita;
        this.horaInicio = horaInicio;
    }

    public LocalDateTime getInicio() {
        return LocalDateTime.of(fechaCita, horaInicio);
    }

    public LocalDateTime getFinExclusivo() {
        return getInicio().plusMinutes((long) servicio.getDuracionMinutos() * cantidad);
    }

    /** Fin como LocalTime el mismo día (exclusivo). */
    public LocalTime getFinExclusivoComoHora() {
        return getFinExclusivo().toLocalTime();
    }

    public String getResumenHorario() {
        return fechaCita + " " + horaInicio + " → " + getFinExclusivoComoHora();
    }

    public Servicio getServicio() {
        return servicio;
    }

    public void setServicio(Servicio servicio) {
        this.servicio = servicio;
    }

    public int getCantidad() {
        return cantidad;
    }

    public void setCantidad(int cantidad) {
        this.cantidad = cantidad;
    }

    public Tatuador getTatuador() {
        return tatuador;
    }

    public void setTatuador(Tatuador tatuador) {
        this.tatuador = tatuador;
    }

    public LocalDate getFechaCita() {
        return fechaCita;
    }

    public void setFechaCita(LocalDate fechaCita) {
        this.fechaCita = fechaCita;
    }

    public LocalTime getHoraInicio() {
        return horaInicio;
    }

    public void setHoraInicio(LocalTime horaInicio) {
        this.horaInicio = horaInicio;
    }

    public int getSubtotal() {
        return servicio.getPrecio() * cantidad;
    }

    public String getSubtotalFormateado() {
        return String.format("$%,d", getSubtotal()).replace(",", ".");
    }
}
