package com.examen.cursoalumno.repository;

import com.examen.cursoalumno.entity.Categoria;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CategoriaRepository extends JpaRepository<Categoria, Long> {
}
