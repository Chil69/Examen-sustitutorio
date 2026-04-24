package com.examen.cursoalumno.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

import java.util.Set;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CursoDTO {
    private Long id;

    @NotBlank
    private String codigo;

    @NotBlank(message = "nombre es obligatorio")
    private String nombre;

    private Integer creditos;
    private String descripcion;

    private Set<Long> categoriaIds;
}
