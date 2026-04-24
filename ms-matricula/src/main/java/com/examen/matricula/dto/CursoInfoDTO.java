package com.examen.matricula.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
public class CursoInfoDTO {
    private Long id;
    private String codigo;
    private String nombre;
    private Integer creditos;
    private String descripcion;
}
