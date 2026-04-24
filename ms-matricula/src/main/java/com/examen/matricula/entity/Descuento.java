package com.examen.matricula.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "descuentos")
@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Descuento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String codigo;

    @Column(nullable = false)
    private String nombre;

    private BigDecimal porcentaje;

    private String descripcion;

    @ManyToMany(mappedBy = "descuentos")
    private Set<Matricula> matriculas = new HashSet<>();
}
