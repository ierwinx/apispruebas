package com.ierwinx.apispruebas.models;

import java.util.List;

import io.swagger.v3.oas.annotations.media.Schema;

public record GenericResponse<T>(

    @Schema(example = "Exito o error")
    String mensaje,
    
    @Schema(example = "Objeto con la respuesta")
    T datos,
    
    @Schema(example = "en caso de error lista de errores")
    List<ErrorDetalle> errores

) { }