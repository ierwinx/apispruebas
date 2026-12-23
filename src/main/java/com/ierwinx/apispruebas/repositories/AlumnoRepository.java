package com.ierwinx.apispruebas.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.ierwinx.apispruebas.entities.Alumno;

public interface AlumnoRepository extends JpaRepository<Alumno, Long> {

    //busquedas mas rebuscadas pero sin meter querys
    List<Alumno> findByGradoAndGrupo(String grado, String grupo);
    
    @Query(value = """
        SELECT *
        FROM alumnos
        WHERE TO_CHAR(TO_DATE(fecha_nacimiento, 'YYYY-MM-DD'), 'MM-DD')
              = TO_CHAR(CURRENT_DATE, 'MM-DD')
        """, nativeQuery = true)
    List<Alumno> buscarCumpleanerosDeHoy();

}
