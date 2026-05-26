package com.inkart.studio.service;

import com.inkart.studio.model.Rol;
import com.inkart.studio.model.Usuario;
import com.inkart.studio.repository.UsuarioRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional(readOnly = true)
    public Optional<Usuario> buscarPorNombreUsuario(String nombreUsuario) {
        return usuarioRepository.findByUsuario(nombreUsuario);
    }

    @Transactional(readOnly = true)
    public Usuario obtenerUsuarioAutenticado() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(auth.getPrincipal())) {
            throw new IllegalStateException("No hay sesión de usuario activa.");
        }
        return usuarioRepository.findByUsuario(auth.getName())
            .orElseThrow(() -> new IllegalStateException("Usuario de sesión no encontrado."));
    }

    @Transactional
    public Usuario registrar(String nombreCompleto, String usuario, String correo, String contrasenaPlana) {
        if (usuarioRepository.existsByUsuario(usuario)) {
            throw new IllegalArgumentException("Ese nombre de usuario ya está registrado.");
        }
        if (usuarioRepository.existsByCorreo(correo)) {
            throw new IllegalArgumentException("Ese correo ya está registrado.");
        }
        Usuario nuevo = new Usuario(
            nombreCompleto,
            usuario,
            correo,
            passwordEncoder.encode(contrasenaPlana),
            Rol.USUARIO
        );
        return usuarioRepository.save(nuevo);
    }

    @Transactional
    public void crearAdminSiNoExiste(String nombreCompleto, String usuario, String correo, String contrasenaPlana) {
        if (usuarioRepository.existsByUsuario(usuario)) {
            return;
        }
        Usuario admin = new Usuario(
            nombreCompleto,
            usuario,
            correo,
            passwordEncoder.encode(contrasenaPlana),
            Rol.ADMIN
        );
        usuarioRepository.save(admin);
    }
}
