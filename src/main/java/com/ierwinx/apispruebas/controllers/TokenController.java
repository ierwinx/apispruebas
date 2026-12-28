package com.ierwinx.apispruebas.controllers;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ierwinx.apispruebas.models.TokenPeticion;
import com.ierwinx.apispruebas.models.TokenResponse;
import com.ierwinx.apispruebas.services.TokenService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;


@RestController
@RequestMapping("/token")
@Tag(name = "Token", description = "Token para autenticarse y poder usar las apis de Alumnos")
public class TokenController {
    
    private final TokenService token;

    public TokenController(TokenService token) {
        this.token = token;
    }

    @SecurityRequirements
    @PostMapping("/autenticar")
    @Operation(summary = "Obtener un token", description = "Se manda en cada petición: Authorization: Bearer <token>. Vale una hora.")
    public TokenResponse autenticar(@Valid @RequestBody TokenPeticion peticion) {
        return token.emitir(peticion);
    }

}
