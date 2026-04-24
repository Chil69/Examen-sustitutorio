package com.examen.matricula.repository;

import com.examen.matricula.entity.Descuento;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DescuentoRepository extends JpaRepository<Descuento, Long> {
    boolean existsByCodigo(String codigo);
}
