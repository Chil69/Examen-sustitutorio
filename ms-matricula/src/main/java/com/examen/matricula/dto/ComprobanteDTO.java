package com.examen.matricula.dto;

import lombok.*;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ComprobanteDTO {
    private Long id;
    private String numero;
    private BigDecimal monto;
    private String metodoPago;
    private String observacion;
}
