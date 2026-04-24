package com.examen.matricula.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DescuentoDTO {

    private Long id;

    @NotBlank
    private String codigo;

    @NotBlank
    private String nombre;

    private BigDecimal porcentaje;

    private String descripcion;
}
