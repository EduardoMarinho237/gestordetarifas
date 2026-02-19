package com.projetoras.gestordetarifas.application.tabelatarifaria.dto.request;

import java.time.LocalDate;
import java.util.List;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PatchTabelaTarifariaRequestDTO {

    private String nome;

    private LocalDate vigenciaInicio;

    private LocalDate vigenciaFim;

    private List<CategoriaTarifaRequestDTO> categorias;
}
