package com.ierwinx.apispruebas.controllers;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.data.web.PagedResourcesAssembler;
import org.springframework.http.HttpStatus;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.FieldError;

import jakarta.persistence.EntityNotFoundException;
import com.ierwinx.apispruebas.models.AlumnoRequest;
import com.ierwinx.apispruebas.models.ErrorDetalle;
import com.ierwinx.apispruebas.services.AlumnoService;

class AlumnosControllerTest {

    @Test
    void devuelveErroresComoObjetosErrorDetalle() {
        var alumno = AlumnoRequest.vacio();
        var resultado = new BeanPropertyBindingResult(alumno, "alumno");
        resultado.addError(new FieldError("alumno", "nombre", "El nombre solo puede contener letras"));
        var controller = new AlumnosController(mock(AlumnoService.class), mock(PagedResourcesAssembler.class));

        var respuesta = controller.crear(alumno, resultado);

        assertEquals(
            List.of(new ErrorDetalle("nombre", "El nombre solo puede contener letras")),
            respuesta.getBody().errores()
        );
    }

    @Test
    void guardarDevuelveErrorSeguroCuandoFallaLaFoto() {
        var alumno = AlumnoRequest.vacio();
        var resultado = new BeanPropertyBindingResult(alumno, "alumno");
        var servicio = mock(AlumnoService.class);
        when(servicio.guardar(alumno)).thenThrow(
            new UncheckedIOException("No se pudo guardar la foto en /ruta/privada", new IOException("fallo de disco"))
        );
        var controller = new AlumnosController(servicio, mock(PagedResourcesAssembler.class));

        var respuesta = controller.crear(alumno, resultado);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, respuesta.getStatusCode());
        assertEquals("No se pudo guardar la foto", respuesta.getBody().mensaje());
        assertEquals(List.of(new ErrorDetalle("foto", "No se pudo guardar la foto")), respuesta.getBody().errores());
    }

    @Test
    void actualizarDevuelveErroresDeValidacion() {
        var alumno = AlumnoRequest.vacio();
        var resultado = new BeanPropertyBindingResult(alumno, "alumno");
        resultado.addError(new FieldError("alumno", "nombre", "El nombre es obligatorio"));
        var controller = new AlumnosController(mock(AlumnoService.class), mock(PagedResourcesAssembler.class));

        var respuesta = controller.actualizar(alumno, resultado, 12L);

        assertEquals(HttpStatus.BAD_REQUEST, respuesta.getStatusCode());
        assertEquals(
            List.of(new ErrorDetalle("nombre", "El nombre es obligatorio")),
            respuesta.getBody().errores()
        );
    }

    @Test
    void actualizarDevuelve404CuandoElAlumnoNoExiste() {
        var alumno = AlumnoRequest.vacio();
        var resultado = new BeanPropertyBindingResult(alumno, "alumno");
        var servicio = mock(AlumnoService.class);
        when(servicio.actualizar(alumno, 12L))
            .thenThrow(new EntityNotFoundException("Alumno no encontrado: 12"));
        var controller = new AlumnosController(servicio, mock(PagedResourcesAssembler.class));

        var respuesta = controller.actualizar(alumno, resultado, 12L);

        assertEquals(HttpStatus.NOT_FOUND, respuesta.getStatusCode());
        assertEquals(
            List.of(new ErrorDetalle("id", "Alumno no encontrado: 12")),
            respuesta.getBody().errores()
        );
    }
}