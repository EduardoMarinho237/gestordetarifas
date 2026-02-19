package com.projetoras.gestordetarifas.application.tabelatarifaria.dto.request;

import java.util.List;

import com.projetoras.gestordetarifas.domain.enums.CategoriaEnum;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CategoriaTarifaRequestDTO {

    @NotNull
    private CategoriaEnum categoria;

    @NotEmpty
    private List<FaixaConsumoRequestDTO> faixas;
}
