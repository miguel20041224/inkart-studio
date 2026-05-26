package com.inkart.studio.service;

import com.inkart.studio.exception.ReglaNegocioException;
import com.inkart.studio.model.Servicio;
import com.inkart.studio.repository.CitaRepository;
import com.inkart.studio.repository.ServicioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class ServicioService {

    private final ServicioRepository repositorio;
    private final CitaRepository citaRepository;

    public ServicioService(ServicioRepository repositorio, CitaRepository citaRepository) {
        this.repositorio = repositorio;
        this.citaRepository = citaRepository;
    }

    @Transactional(readOnly = true)
    public List<Servicio> obtenerTodos() {
        return repositorio.findAll();
    }

    @Transactional(readOnly = true)
    public Optional<Servicio> buscarPorId(Long id) {
        return repositorio.findById(id);
    }

    public Servicio guardar(Servicio s) {
        return repositorio.save(s);
    }

    @Transactional
    public void eliminarPorId(Long id) {
        if (!repositorio.existsById(id)) {
            throw new ReglaNegocioException("Servicio no encontrado.");
        }
        if (citaRepository.existsByServicioId(id)) {
            throw new ReglaNegocioException(
                "No se puede eliminar este servicio porque tiene reservas registradas en el sistema.");
        }
        repositorio.deleteById(id);
    }
}
