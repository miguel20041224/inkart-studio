package com.inkart.studio.service;

import com.inkart.studio.model.Tatuador;
import com.inkart.studio.repository.TatuadorRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class TatuadorService {

    private final TatuadorRepository repositorio;

    public TatuadorService(TatuadorRepository repositorio) {
        this.repositorio = repositorio;
    }

    @Transactional(readOnly = true)
    public List<Tatuador> obtenerTodos() {
        return repositorio.findAll();
    }

    @Transactional(readOnly = true)
    public Optional<Tatuador> buscarPorId(Long id) {
        return repositorio.findById(id);
    }

    public Tatuador guardar(Tatuador t) {
        return repositorio.save(t);
    }
}
