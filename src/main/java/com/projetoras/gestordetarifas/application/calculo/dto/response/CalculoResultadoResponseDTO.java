package com.projetoras.gestordetarifas.application.calculo.dto.response;

import java.math.BigDecimal;
import java.util.List;

import com.projetoras.gestordetarifas.domain.enums.CategoriaEnum;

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
public class CalculoResultadoResponseDTO {

    private CategoriaEnum categoria;
    private Integer consumoTotal;
    private BigDecimal valorTotal;
    private List<DetalhamentoFaixaDTO> detalhamento;

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class DetalhamentoFaixaDTO {

        private FaixaDTO faixa;
        private Integer m3Cobrados;
        private BigDecimal valorUnitario;
        private BigDecimal subtotal;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class FaixaDTO {

        private Integer inicio;
        private Integer fim;
    }
}
