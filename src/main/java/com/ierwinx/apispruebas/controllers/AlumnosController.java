package com.ierwinx.apispruebas.controllers;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ierwinx.apispruebas.entities.Alumno;
import com.ierwinx.apispruebas.models.AlumnoRequest;
import com.ierwinx.apispruebas.models.GenericResponse;
import com.ierwinx.apispruebas.services.AlumnoService;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;


@RestController
@RequestMapping("/alumnos")
public class AlumnosController {

    private final AlumnoService alumnoService;

    public AlumnosController(AlumnoService alumnoService) {
        this.alumnoService = alumnoService;
    }
    
    @PostMapping("/guardar")
    public ResponseEntity<GenericResponse> crear(@Valid @ModelAttribute("alumno") AlumnoRequest alumno) {
        Alumno alumnosalida = alumnoService.guardar(alumno);
        if (alumnosalida.getId() != null) {
            return ResponseEntity.status(HttpStatus.CREATED).body(new GenericResponse("Éxito al guardar"));
        }
        return ResponseEntity.badRequest().body(new GenericResponse("Error al guardar"));
    }

    @GetMapping("/findAll")
    public List<Alumno> getMethodName() {
        return alumnoService.getAllAlumnos();
    }
    

}
