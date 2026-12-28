package com.ierwinx.apispruebas.models;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

public record TokenPeticion(
    
    @Schema(example = "direccion@escuela.local") 
    @NotBlank 
    String correo,

    @Schema(example = "admin123") 
    @NotBlank 
    String contrasena

) {}
