package com.examen.matricula.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MatriculaDTO {

    private Long id;

    @NotBlank(message = "codigoMatricula es obligatorio")
    private String codigoMatricula;

    @NotNull(message = "idAlumno es obligatorio")
    private Long idAlumno;

    private LocalDate fecha;

    private String ciclo;

    private String estado;

    private ComprobanteDTO comprobante;

    private List<Long> cursoIds;

    private Set<Long> descuentoIds;

    // datos traidos del otro servicio via feign
    private AlumnoInfoDTO alumno;
    private List<CursoInfoDTO> cursos;
}
