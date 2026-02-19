package com.projetoras.gestordetarifas.application.calculo.dto.response;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CalculoPersistidoResponseDTO {

    private UUID uuid;
    private Integer consumoInformado;
    private String categoria;
    private UUID tabelaTarifariaUuid;
    private Instant dataHoraCalculo;
    private BigDecimal valorTotal;
    private List<DetalheFaixaCalculoPersistidoResponseDTO> detalhes;

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class DetalheFaixaCalculoPersistidoResponseDTO {

        private Integer inicioFaixa;
        private Integer fimFaixa;
        private Integer consumoNaFaixa;
        private BigDecimal valorUnitario;
        private BigDecimal subtotal;
    }
}
