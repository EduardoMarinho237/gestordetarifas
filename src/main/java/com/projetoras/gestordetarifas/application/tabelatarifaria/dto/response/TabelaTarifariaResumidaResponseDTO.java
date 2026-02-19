package com.projetoras.gestordetarifas.application.tabelatarifaria.dto.response;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import com.projetoras.gestordetarifas.domain.enums.CategoriaEnum;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TabelaTarifariaResumidaResponseDTO {

    private UUID uuid;
    private String nome;
    private LocalDate vigenciaInicio;
    private LocalDate vigenciaFim;
    private CategoriaEnum categoria;
    private List<FaixaConsumoResumidaResponseDTO> faixas;

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class FaixaConsumoResumidaResponseDTO {
        private Integer inicio;
        private Integer fim;
        private java.math.BigDecimal valorUnitario;
    }
}
