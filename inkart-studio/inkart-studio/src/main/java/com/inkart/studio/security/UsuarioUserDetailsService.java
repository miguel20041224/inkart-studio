package com.inkart.studio.security;

import com.inkart.studio.model.Rol;
import com.inkart.studio.model.Usuario;
import com.inkart.studio.repository.UsuarioRepository;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UsuarioUserDetailsService implements UserDetailsService {

    private final UsuarioRepository usuarioRepository;

    public UsuarioUserDetailsService(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Usuario u = usuarioRepository.findByUsuario(username)
            .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado: " + username));
        String authority = u.getRol() == Rol.ADMIN ? "ROLE_ADMIN" : "ROLE_USUARIO";
        return User.builder()
            .username(u.getUsuario())
            .password(u.getContrasena())
            .authorities(List.of(new SimpleGrantedAuthority(authority)))
            .build();
    }
}
