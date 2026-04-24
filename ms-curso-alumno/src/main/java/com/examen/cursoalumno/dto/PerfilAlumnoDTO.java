package com.examen.cursoalumno.dto;

import lombok.*;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PerfilAlumnoDTO {
    private Long id;
    private String direccion;
    private String telefono;
    private LocalDate fechaNacimiento;
    private String carrera;
}
