package com.examen.matricula.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
public class AlumnoInfoDTO {
    private Long id;
    private String codigo;
    private String nombres;
    private String apellidos;
    private String email;
}
