package com.projetoras.gestordetarifas.application.tabelatarifaria.dto.response;

import java.util.List;

import com.projetoras.gestordetarifas.domain.enums.CategoriaEnum;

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
public class CategoriaTarifaResponseDTO {

    private CategoriaEnum categoria;
    private List<FaixaConsumoResponseDTO> faixas;
}
