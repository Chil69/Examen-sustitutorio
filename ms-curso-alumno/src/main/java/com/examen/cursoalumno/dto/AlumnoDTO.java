package com.examen.cursoalumno.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AlumnoDTO {

    private Long id;

    @NotBlank(message = "el codigo es obligatorio")
    private String codigo;

    @NotBlank
    private String nombres;

    @NotBlank
    private String apellidos;

    @Email
    private String email;

    private PerfilAlumnoDTO perfil;
}
