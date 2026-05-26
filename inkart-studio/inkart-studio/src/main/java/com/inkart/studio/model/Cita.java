package com.inkart.studio.model;

import jakarta.persistence.*;

import java.time.LocalDate;
import java.time.LocalTime;

@Entity
@Table(name = "reservas")
public class Cita {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.EAGER)
    @JoinColumn(name = "servicio_id", nullable = false)
    private Servicio servicio;

    @ManyToOne(optional = false, fetch = FetchType.EAGER)
    @JoinColumn(name = "tatuador_id", nullable = false)
    private Tatuador tatuador;

    @ManyToOne(optional = false, fetch = FetchType.EAGER)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    @Column(nullable = false)
    private LocalDate fecha;

    @Column(name = "horario", nullable = false)
    private LocalTime inicio;

    @Column(nullable = false)
    private LocalTime fin;

    @Column(name = "tiempo_estimado", nullable = false)
    private int tiempoEstimado;

    @Column(nullable = false)
    private int cantidad;

    @Column(nullable = false)
    private int subtotal;

    @Column(nullable = false)
    private int total;

    public Cita() {}

    public Cita(
            Tatuador tatuador,
            Servicio servicio,
            Usuario usuario,
            LocalDate fecha,
            LocalTime inicio,
            LocalTime fin,
            int tiempoEstimado,
            int cantidad,
            int subtotal,
            int total) {
        this.tatuador = tatuador;
        this.servicio = servicio;
        this.usuario = usuario;
        this.fecha = fecha;
        this.inicio = inicio;
        this.fin = fin;
        this.tiempoEstimado = tiempoEstimado;
        this.cantidad = cantidad;
        this.subtotal = subtotal;
        this.total = total;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Tatuador getTatuador() {
        return tatuador;
    }

    public void setTatuador(Tatuador tatuador) {
        this.tatuador = tatuador;
    }

    public Servicio getServicio() {
        return servicio;
    }

    public void setServicio(Servicio servicio) {
        this.servicio = servicio;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public void setFecha(LocalDate fecha) {
        this.fecha = fecha;
    }

    public LocalTime getInicio() {
        return inicio;
    }

    public void setInicio(LocalTime inicio) {
        this.inicio = inicio;
    }

    public LocalTime getFin() {
        return fin;
    }

    public void setFin(LocalTime fin) {
        this.fin = fin;
    }

    public int getCantidad() {
        return cantidad;
    }

    public void setCantidad(int cantidad) {
        this.cantidad = cantidad;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
    }

    public int getTiempoEstimado() {
        return tiempoEstimado;
    }

    public void setTiempoEstimado(int tiempoEstimado) {
        this.tiempoEstimado = tiempoEstimado;
    }

    public int getSubtotal() {
        return subtotal;
    }

    public void setSubtotal(int subtotal) {
        this.subtotal = subtotal;
    }

    public int getTotal() {
        return total;
    }

    public void setTotal(int total) {
        this.total = total;
    }

    public String getSubtotalFormateado() {
        return String.format("$%,d", subtotal).replace(",", ".");
    }

    public String getTotalFormateado() {
        return String.format("$%,d", total).replace(",", ".");
    }
}
