package com.projetoras.gestordetarifas.application.tabelatarifaria.dto.request;

import java.time.LocalDate;
import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CadastroLoteRequestDTO {

    @NotEmpty
    @Valid
    private List<TabelaLoteDTO> tabelas;

    @Getter
    @Setter
    public static class TabelaLoteDTO {

        @NotEmpty
        private String nome;

        @NotNull
        private LocalDate vigenciaInicio;

        private LocalDate vigenciaFim;

        @NotEmpty
        @Valid
        private List<CategoriaTarifaRequestDTO> categorias;
    }
}
