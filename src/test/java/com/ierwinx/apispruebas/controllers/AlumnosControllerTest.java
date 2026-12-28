package com.ierwinx.apispruebas.controllers;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.web.PagedResourcesAssembler;
import org.springframework.http.HttpStatus;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.FieldError;

import jakarta.persistence.EntityNotFoundException;
import com.ierwinx.apispruebas.entities.Alumno;
import com.ierwinx.apispruebas.models.AlumnoRequest;
import com.ierwinx.apispruebas.models.ErrorDetalle;
import com.ierwinx.apispruebas.services.AlumnoService;

@SpringBootTest
class AlumnosControllerTest {

    @Test
    void devuelveErroresComoObjetosErrorDetalle() {
        var alumno = AlumnoRequest.vacio();
        var resultado = new BeanPropertyBindingResult(alumno, "alumno");
        resultado.addError(new FieldError("alumno", "nombre", "El nombre solo puede contener letras"));
        var servicio = mock(AlumnoService.class);
        var controller = new AlumnosController(servicio, mock(PagedResourcesAssembler.class));

        var respuesta = controller.crear(alumno, resultado);

        assertEquals(HttpStatus.BAD_REQUEST, respuesta.getStatusCode());
        assertEquals("Error al guardar", respuesta.getBody().mensaje());
        assertEquals(List.of(new ErrorDetalle("nombre", "El nombre solo puede contener letras")), respuesta.getBody().errores());
        verify(servicio, never()).guardar(alumno);
    }

    @Test
    void crearDevuelve201CuandoElServicioGuardaElAlumno() {
        var alumno = new AlumnoRequest("Ana", "Lopez", "2015-09-09", "A-007", 3, "B", null);
        var resultado = new BeanPropertyBindingResult(alumno, "alumno");
        var guardado = new Alumno(7L, "Ana", "Lopez", "2015-09-09", "A-007", 3, "B", null);
        var servicio = mock(AlumnoService.class);
        when(servicio.guardar(alumno)).thenReturn(guardado);
        var controller = new AlumnosController(servicio, mock(PagedResourcesAssembler.class));

        var respuesta = controller.crear(alumno, resultado);

        assertEquals(HttpStatus.CREATED, respuesta.getStatusCode());
        assertEquals("Éxito al guardar", respuesta.getBody().mensaje());
        assertEquals(guardado, respuesta.getBody().datos());
        verify(servicio).guardar(alumno);
    }

    @Test
    void guardarDevuelveErrorDelServicioCuandoFallaLaFoto() {
        var alumno = AlumnoRequest.vacio();
        var resultado = new BeanPropertyBindingResult(alumno, "alumno");
        var servicio = mock(AlumnoService.class);
        when(servicio.guardar(alumno)).thenThrow(
            new UncheckedIOException("No se pudo guardar la foto en /ruta/privada", new IOException("fallo de disco"))
        );
        var controller = new AlumnosController(servicio, mock(PagedResourcesAssembler.class));

        var respuesta = controller.crear(alumno, resultado);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, respuesta.getStatusCode());
        assertEquals("Error al guardar", respuesta.getBody().mensaje());
        assertEquals(
            List.of(new ErrorDetalle("id", "No se pudo guardar la foto en /ruta/privada")),
            respuesta.getBody().errores()
        );
        verify(servicio).guardar(alumno);
    }

    @Test
    void actualizarDevuelveErroresDeValidacion() {
        var alumno = AlumnoRequest.vacio();
        var resultado = new BeanPropertyBindingResult(alumno, "alumno");
        resultado.addError(new FieldError("alumno", "nombre", "El nombre es obligatorio"));
        var servicio = mock(AlumnoService.class);
        var controller = new AlumnosController(servicio, mock(PagedResourcesAssembler.class));

        var respuesta = controller.actualizar(alumno, resultado, 12L);

        assertEquals(HttpStatus.BAD_REQUEST, respuesta.getStatusCode());
        assertEquals("Error al actualizar", respuesta.getBody().mensaje());
        assertEquals(List.of(new ErrorDetalle("nombre", "El nombre es obligatorio")), respuesta.getBody().errores());
        verify(servicio, never()).actualizar(alumno, 12L);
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
        assertEquals("Alumno no encontrado", respuesta.getBody().mensaje());
        assertEquals(
            List.of(new ErrorDetalle("id", "Alumno no encontrado: 12")),
            respuesta.getBody().errores()
        );
    }
}