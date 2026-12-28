package com.ierwinx.apispruebas.models;

public record TokenResponse(
    
    String token, 
    String tipo, 
    long expiraEnSegundos

) {}
