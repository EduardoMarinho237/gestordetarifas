package com.projetoras.gestordetarifas.application.tabelatarifaria.dto.response;

import java.time.LocalDate;
import java.util.List;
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
public class TabelaTarifariaResponseDTO {

    private UUID uuid;
    private String nome;
    private LocalDate vigenciaInicio;
    private LocalDate vigenciaFim;
    private List<CategoriaTarifaResponseDTO> categorias;
}
