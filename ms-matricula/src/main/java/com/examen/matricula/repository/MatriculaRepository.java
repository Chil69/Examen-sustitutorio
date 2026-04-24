package com.examen.matricula.repository;

import com.examen.matricula.entity.Matricula;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MatriculaRepository extends JpaRepository<Matricula, Long> {
    boolean existsByCodigoMatricula(String codigo);
}
