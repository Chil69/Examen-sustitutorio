package com.examen.matricula.client;

import com.examen.matricula.config.FeignConfig;
import com.examen.matricula.dto.AlumnoInfoDTO;
import com.examen.matricula.dto.CursoInfoDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "ms-curso-alumno", url = "${ms-curso-alumno.url}", configuration = FeignConfig.class)
public interface CursoAlumnoClient {

    @GetMapping("/api/v1/alumnos/{id}")
    AlumnoInfoDTO obtenerAlumno(@PathVariable("id") Long id);

    @GetMapping("/api/v1/cursos/{id}")
    CursoInfoDTO obtenerCurso(@PathVariable("id") Long id);
}
