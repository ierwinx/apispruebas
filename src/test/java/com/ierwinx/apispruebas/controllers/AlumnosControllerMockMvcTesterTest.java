package com.ierwinx.apispruebas.controllers;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.HttpStatus;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.assertj.MockMvcTester;

import com.ierwinx.apispruebas.entities.Alumno;
import com.ierwinx.apispruebas.services.AlumnoService;


@WebMvcTest(AlumnosController.class)
@AutoConfigureMockMvc(addFilters = false)
class AlumnosControllerMockMvcTesterTest {

    @Autowired
    private MockMvcTester mvc;

    @MockitoBean
    private AlumnoService alumnoService;

    @Test
    void buscarPorIdDevuelveElAlumnoEncontrado() {
        when(alumnoService.obtenerid(7L)).thenReturn(Optional.of(
            new Alumno(7L, "Ana", "Lopez", "2015-09-09", "A-007", 3, "B", null)
        ));

        assertThat(mvc.get().uri("/alumnos/findBy/{id}", 7))
            .hasStatusOk()
            .bodyJson()
            .extractingPath("$.datos.id").isEqualTo(7);
    }

    @Test
    void buscarTodosDevuelveUnaListaDeAlumnos() {
        when(alumnoService.getAllAlumnos()).thenReturn(List.of(
            new Alumno(7L, "Ana", "Lopez", "2015-09-09", "A-007", 3, "B", null)
        ));

        assertThat(mvc.get().uri("/alumnos/findAll"))
            .hasStatusOk()
            .bodyJson()
            .extractingPath("$.datos[0].nombre").isEqualTo("Ana");
    }

    @Test
    void buscarPorIdInexistenteDevuelveBadRequest() {
        when(alumnoService.obtenerid(99L)).thenReturn(Optional.empty());

        assertThat(mvc.get().uri("/alumnos/findBy/{id}", 99))
            .hasStatus(HttpStatus.BAD_REQUEST);
    }
}