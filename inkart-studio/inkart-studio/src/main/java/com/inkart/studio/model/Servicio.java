package com.inkart.studio.model;

import jakarta.persistence.*;

@Entity
@Table(name = "servicios_tatuajes")
public class Servicio {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 160)
    private String nombre;

    @Column(nullable = false)
    private int precio;

    @Column(name = "tiempo_estimado", nullable = false)
    private int duracionMinutos;

    @Column(nullable = false, length = 80)
    private String tipo;

    @Column(name = "imagen_url", nullable = false, length = 255)
    private String imagenUrl;

    public Servicio() {}

    public Servicio(String nombre, int precio, int duracionMinutos, String tipo, String imagenUrl) {
        this.nombre = nombre;
        this.precio = precio;
        this.duracionMinutos = duracionMinutos;
        this.tipo = tipo;
        this.imagenUrl = imagenUrl;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public int getPrecio() {
        return precio;
    }

    public void setPrecio(int precio) {
        this.precio = precio;
    }

    public int getDuracionMinutos() {
        return duracionMinutos;
    }

    public void setDuracionMinutos(int duracionMinutos) {
        this.duracionMinutos = duracionMinutos;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public String getImagenUrl() {
        return imagenUrl;
    }

    public void setImagenUrl(String imagenUrl) {
        this.imagenUrl = imagenUrl;
    }

    public String getPrecioFormateado() {
        return String.format("$%,d", precio).replace(",", ".");
    }

    public int duracionTotalMinutos(int cantidad) {
        return duracionMinutos * cantidad;
    }
}
