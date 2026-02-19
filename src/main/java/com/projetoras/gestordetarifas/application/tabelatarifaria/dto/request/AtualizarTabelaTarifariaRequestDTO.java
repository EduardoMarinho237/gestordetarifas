package com.projetoras.gestordetarifas.application.tabelatarifaria.dto.request;

import java.time.LocalDate;
import java.util.List;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AtualizarTabelaTarifariaRequestDTO {

    @NotBlank
    private String nome;

    @NotNull
    private LocalDate vigenciaInicio;

    private LocalDate vigenciaFim;

    @NotEmpty
    private List<CategoriaTarifaRequestDTO> categorias;
}
