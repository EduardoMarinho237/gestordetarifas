package com.projetoras.gestordetarifas.application.tabelatarifaria.dto.request;

import java.math.BigDecimal;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class FaixaConsumoRequestDTO {

    @NotNull
    @PositiveOrZero
    private Integer inicio;

    private Integer fim;

    @NotNull
    @Positive
    private BigDecimal valorUnitario;
}
