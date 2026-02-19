package com.projetoras.gestordetarifas.application.tabelatarifaria.dto.response;

import java.math.BigDecimal;
import java.util.UUID;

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
public class FaixaConsumoResponseDTO {

    private UUID uuid;
    private Integer inicio;
    private Integer fim;
    private BigDecimal valorUnitario;
}
