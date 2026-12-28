package com.ierwinx.apispruebas.repositories;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ierwinx.apispruebas.entities.Rol;
import com.ierwinx.apispruebas.entities.Usuario;

public interface UsuarioReposotory extends JpaRepository<Usuario, Long> {
    
    Optional<Usuario> findByCorreo(String correo);

    long countByRol(Rol rol);

}
