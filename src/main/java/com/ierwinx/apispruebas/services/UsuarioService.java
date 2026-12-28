package com.ierwinx.apispruebas.services;

import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.ierwinx.apispruebas.repositories.UsuarioReposotory;

@Service
public class UsuarioService implements UserDetailsService {

    private final UsuarioReposotory usuarioReposotory;

    public UsuarioService(UsuarioReposotory usuarioReposotory) {
        this.usuarioReposotory = usuarioReposotory;
    }

    @Override
    public UserDetails loadUserByUsername(String correo) {
        return usuarioReposotory.findByCorreo(correo)
            .map(usuario ->
                User.withUsername(usuario.getCorreo())
                    .password(usuario.getContrasena())
                    .roles(usuario.getRol().name())
                    .build()
            )
            .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado"));
    }

}