package com.projetoras.gestordetarifas.application.calculo.dto.response;

import java.math.BigDecimal;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class DetalheFaixaCalculoResponseDTO {

    private Integer inicioFaixa;
    private Integer fimFaixa;
    private Integer consumoNaFaixa;
    private BigDecimal valorUnitario;
    private BigDecimal subtotal;
}
