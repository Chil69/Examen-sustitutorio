package com.examen.cursoalumno.repository;

import com.examen.cursoalumno.entity.Alumno;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AlumnoRepository extends JpaRepository<Alumno, Long> {
    Optional<Alumno> findByCodigo(String codigo);
    boolean existsByCodigo(String codigo);
}
