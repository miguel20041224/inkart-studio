package com.inkart.studio.config;

import com.inkart.studio.model.Servicio;
import com.inkart.studio.model.Tatuador;
import com.inkart.studio.repository.ServicioRepository;
import com.inkart.studio.repository.TatuadorRepository;
import com.inkart.studio.service.UsuarioService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.stereotype.Component;

@Component
public class DatosInicialesRunner implements CommandLineRunner {

    private static final String[] EXTENSIONES_IMAGEN = { "jpg", "jpeg", "png", "webp", "gif", "svg" };

    private final TatuadorRepository tatuadorRepository;
    private final ServicioRepository servicioRepository;
    private final ResourceLoader resourceLoader;
    private final UsuarioService usuarioService;

    public DatosInicialesRunner(
            TatuadorRepository tatuadorRepository,
            ServicioRepository servicioRepository,
            ResourceLoader resourceLoader,
            UsuarioService usuarioService) {
        this.tatuadorRepository = tatuadorRepository;
        this.servicioRepository = servicioRepository;
        this.resourceLoader = resourceLoader;
        this.usuarioService = usuarioService;
    }

    @Override
    public void run(String... args) {
        usuarioService.crearAdminSiNoExiste(
            "Administrador InkArt",
            "admin",
            "admin@inkart.studio",
            "admin123"
        );

        sincronizarUrlsImagenConArchivosEnStatic();

        if (tatuadorRepository.count() == 0) {
            tatuadorRepository.save(new Tatuador("Carlos Mendoza", "Realista y Retrato", 8, "/images/carlos.jpg"));
            tatuadorRepository.save(new Tatuador("Valentina Ríos", "Minimalista y Acuarela", 5, "/images/valentina.jpg"));
            tatuadorRepository.save(new Tatuador("Diego Torres", "Tribal y Blackwork", 10, "/images/diego.jpg"));
        }

        if (servicioRepository.count() == 0) {
            servicioRepository.save(new Servicio("Minimalista pequeño", 80000, 30, "Minimalista", "/images/minimalista.jpg"));
            servicioRepository.save(new Servicio("Frase corta", 100000, 45, "Lettering", "/images/lettering.jpg"));
            servicioRepository.save(new Servicio("Tribal brazo", 200000, 90, "Tribal", "/images/tribal.jpg"));
            servicioRepository.save(new Servicio("Realista pequeño", 250000, 120, "Realista", "/images/realista.jpg"));
            servicioRepository.save(new Servicio("Anime mediano", 180000, 90, "Anime", "/images/anime.jpg"));
            servicioRepository.save(new Servicio("Geométrico", 150000, 60, "Geométrico", "/images/geometrico.jpg"));
            servicioRepository.save(new Servicio("Blackwork", 220000, 100, "Blackwork", "/images/blackwork.jpg"));
            servicioRepository.save(new Servicio("Acuarela", 200000, 90, "Acuarela", "/images/acuarela.jpg"));
            servicioRepository.save(new Servicio("Retrato realista", 400000, 180, "Realista", "/images/retrato.jpg"));
            servicioRepository.save(new Servicio("Tatuaje espalda completa", 800000, 300, "Grande", "/images/grande.jpg"));
        }
    }

    /**
     * Ajusta {@code imagen_url} en BD para que coincida con un archivo real bajo {@code classpath:/static/images/}
     * (p. ej. tenías {@code .svg} en BD pero subiste {@code carlos.png}).
     */
    private void sincronizarUrlsImagenConArchivosEnStatic() {
        tatuadorRepository.findAll().forEach(t -> {
            String r = resolverRutaImagen(t.getImagenUrl());
            if (r != null && !r.equals(t.getImagenUrl())) {
                t.setImagenUrl(r);
                tatuadorRepository.save(t);
            }
        });
        servicioRepository.findAll().forEach(s -> {
            String r = resolverRutaImagen(s.getImagenUrl());
            if (r != null && !r.equals(s.getImagenUrl())) {
                s.setImagenUrl(r);
                servicioRepository.save(s);
            }
        });
    }

    private String resolverRutaImagen(String url) {
        if (url == null || !url.startsWith("/images/")) {
            return null;
        }
        String file = url.substring("/images/".length());
        int dot = file.lastIndexOf('.');
        String base = dot > 0 ? file.substring(0, dot) : file;
        for (String ext : EXTENSIONES_IMAGEN) {
            Resource res = resourceLoader.getResource("classpath:/static/images/" + base + "." + ext);
            if (res.exists()) {
                return "/images/" + base + "." + ext;
            }
        }
        return null;
    }
}
