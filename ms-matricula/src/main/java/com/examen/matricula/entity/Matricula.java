package com.examen.matricula.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Entity
@Table(name = "matriculas")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Matricula {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String codigoMatricula;

    @Column(nullable = false)
    private Long idAlumno;

    @Column(nullable = false)
    private LocalDate fecha;

    private String ciclo;

    private String estado;

    @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.LAZY, orphanRemoval = true)
    @JoinColumn(name = "comprobante_id")
    private Comprobante comprobante;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "matricula_cursos", joinColumns = @JoinColumn(name = "matricula_id"))
    @Column(name = "id_curso")
    private List<Long> cursoIds = new ArrayList<>();

    @ManyToMany(cascade = { CascadeType.PERSIST, CascadeType.MERGE })
    @JoinTable(
            name = "matricula_descuento",
            joinColumns = @JoinColumn(name = "matricula_id"),
            inverseJoinColumns = @JoinColumn(name = "descuento_id")
    )
    private Set<Descuento> descuentos = new HashSet<>();
}
