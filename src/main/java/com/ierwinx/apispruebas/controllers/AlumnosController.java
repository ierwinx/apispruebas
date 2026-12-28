package com.ierwinx.apispruebas.controllers;

import java.io.UncheckedIOException;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.web.PagedResourcesAssembler;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.PagedModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ierwinx.apispruebas.entities.Alumno;
import com.ierwinx.apispruebas.models.AlumnoRequest;
import com.ierwinx.apispruebas.models.ErrorDetalle;
import com.ierwinx.apispruebas.models.GenericResponse;
import com.ierwinx.apispruebas.services.AlumnoService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/alumnos")
@Tag(name = "Alumnos", description = "CRUD con la informacion de los alumnos") // esto es solo para el swagger
public class AlumnosController {

    private final AlumnoService alumnoService;
    private final PagedResourcesAssembler<Alumno> pagedAssembler;

    public AlumnosController(AlumnoService alumnoService, PagedResourcesAssembler<Alumno> pagedAssembler) {
        this.alumnoService = alumnoService;
        this.pagedAssembler = pagedAssembler;
    }

    @GetMapping("/findAll")
    @ApiResponse(responseCode = "200", description = "Alumnos encontrados")
    @ApiResponse(responseCode = "400", description = "No existe el id del alumno")
    @Operation(summary = "Obtener todos los alumnos", description = "Permite obtener toda la lista de alumnos sin excepción")
    public ResponseEntity<GenericResponse<?>> obtenerTodos() {
        List<Alumno> alumnos = alumnoService.getAllAlumnos();
        if (alumnos == null || alumnos.isEmpty()) {
            return ResponseEntity.badRequest().body(new GenericResponse<>("No hay informacion en la bd", null, null));
        }
        return ResponseEntity.status(HttpStatus.OK).body(new GenericResponse<>("lista de alumnos", alumnos, null));
    }

    @GetMapping("/findAllperPage")
    @ApiResponse(responseCode = "200", description = "Alumnos encontrados")
    @ApiResponse(responseCode = "400", description = "No existe el id del alumno")
    @Operation(summary = "Obtener todos los alumnos paginados", description = "Permite obtener toda la lista de alumnos pero por paginas para no saturar la vista")
    public ResponseEntity<GenericResponse<PagedModel<EntityModel<Alumno>>>> obtenerTodos(@PageableDefault(size = 10, sort = "id") Pageable pagina) {
        Page<Alumno> alumnos = alumnoService.getAllAlumnosPaginado(pagina);
        if (alumnos == null || alumnos.isEmpty()) {
            return ResponseEntity.badRequest().body(new GenericResponse<>("No hay informacion en la bd", null, null));
        }
        PagedModel<EntityModel<Alumno>> salida = pagedAssembler.toModel(alumnos);
        return ResponseEntity.status(HttpStatus.OK).body(new GenericResponse<>("lista de alumnos", salida, null));
    }

    @GetMapping("/findBy/{id}")
    @ApiResponse(responseCode = "200", description = "Alumno encontrado")
    @ApiResponse(responseCode = "400", description = "No existe el id del alumno")
    @Operation(summary = "Obtener alumno por id", description = "Obtiene los detalles de un alumno")
    public ResponseEntity<GenericResponse<?>> obtenerporID(@PathVariable Long id) {
        Optional<Alumno> alumnoEncontrado = alumnoService.obtenerid(id);
        if (alumnoEncontrado.isEmpty()) {
            return ResponseEntity.badRequest().body(new GenericResponse<>("No hay informacion en la bd", null, null));
        }

        return ResponseEntity.status(HttpStatus.OK).body(new GenericResponse<>("exito al eliminar", alumnoEncontrado, null));
    }

    @PostMapping("/guardar")
    @ApiResponse(responseCode = "201", description = "Alumno guardado")
    @ApiResponse(responseCode = "400", description = "Problemas en algun campo mandado en el response")
    @ApiResponse(responseCode = "500", description = "Error al guardar un alumno")
    @Operation(summary = "Guarda alumno nuevo", description = "Permite crear un alumno nuevo en la BD")
    public ResponseEntity<GenericResponse<?>> crear(@Valid @ModelAttribute("alumno") AlumnoRequest alumno, BindingResult resultado) {
        if (resultado.hasErrors()) {
            var errores = resultado.getFieldErrors().stream()
                .map(error -> new ErrorDetalle(error.getField(), error.getDefaultMessage()))
                .toList();
            return ResponseEntity.badRequest().body(new GenericResponse<>("Error al guardar", null, errores));
        }

        try {
            Alumno alumnosalida = alumnoService.guardar(alumno);
            return ResponseEntity.status(HttpStatus.CREATED).body(new GenericResponse<>("Éxito al guardar", alumnosalida, null));
        } catch (UncheckedIOException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(new GenericResponse<>("Error al guardar", null, List.of(new ErrorDetalle("id", e.getMessage()))));
        }
    }

    @PutMapping("/actualizar/{id}")
    @ApiResponse(responseCode = "201", description = "Alumno actualizado")
    @ApiResponse(responseCode = "400", description = "Problemas en algun campo mandado en el response")
    @ApiResponse(responseCode = "404", description = "Alumno no encntrado")
    @Operation(summary = "Actualiza alumno por id", description = "Permite actualizar un alumno por id y manda todos sus nuevos datos")
    public ResponseEntity<GenericResponse<?>> actualizar(@Valid @ModelAttribute("alumno") AlumnoRequest alumno, BindingResult resultado, @PathVariable Long id) {
        if (resultado.hasErrors()) {
            var errores = resultado.getFieldErrors().stream()
                .map(error -> new ErrorDetalle(error.getField(), error.getDefaultMessage()))
                .toList();
            return ResponseEntity.badRequest().body(new GenericResponse<>("Error al actualizar", null, errores));
        }

        try {
            Alumno alumnoactualizado = alumnoService.actualizar(alumno, id);
            return ResponseEntity.ok(new GenericResponse<>("Éxito al actualizar", alumnoactualizado, null));
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(new GenericResponse<>("Alumno no encontrado", null,
                    List.of(new ErrorDetalle("id", e.getMessage()))));
        }
    }

    @DeleteMapping("/delete/{id}")
    @ApiResponse(responseCode = "200", description = "Alumno eliminado")
    @ApiResponse(responseCode = "401", description = "Id de Alumno no eliminado")
    @Operation(summary = "Elimina alumno por id", description = "Permite eliminar a un alumno con su ID")
    public ResponseEntity<GenericResponse<?>> eliminarporID(@PathVariable Long id) {
        alumnoService.eliminar(id);
        return ResponseEntity.status(HttpStatus.OK).body(new GenericResponse<>("exito al eliminar", null, null));
    }

}
