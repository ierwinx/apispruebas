package com.ierwinx.apispruebas.models;

import org.springframework.web.multipart.MultipartFile;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Pattern;

public record AlumnoRequest(

    @Schema(example = "Juanita") // son solo para los swaggers
    @NotBlank(message = "El nombre es obligatorio")
    @Size(min = 3, max = 20, message = "El nombre debe tener entre 3 y 20 caracteres")
    @Pattern(regexp = "^[a-zA-Z]+$", message = "El nombre solo puede contener letras")
    String nombre,
    
    @Schema(example = "Hernandez")
    @NotBlank(message = "El nombre es obligatorio")
    @Size(min = 3, max = 20, message = "El nombre debe tener entre 3 y 20 caracteres")
    @Pattern(regexp = "^[a-zA-Z ]+$", message = "El nombre solo puede contener letras")
    String apellidos,
    
    @Schema(example = "2015-09-09")
    @Pattern(regexp = "^\\d{4}-\\d{2}-\\d{2}$", message = "Formato inválido. Ejemplo: 2015-09-09")
    String fechaNacimiento,
    
    @Schema(example = "A-006")
    @Pattern(regexp = "^[A-Z]-\\d{3}$", message = "Formato inválido. Ejemplo: A-006")
    String matricula,
    
    @Schema(example = "1")
    @Min(value = 1, message = "El minimo es primer grado")
    @Max(value = 6, message = "El maximo es sexto grado")
    int grado,
    
    @Schema(example = "B")
    @Pattern(regexp = "^[ABC]$", message = "Solo se permite A, B o C")
    String grupo,

    MultipartFile foto

) {

    public static AlumnoRequest vacio() {
        return new AlumnoRequest("", "", "", "", 0, "", null);
    }

}