package com.projetoras.gestordetarifas.application.calculo.dto.request;

import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CalculoLoteRequestDTO {

    @NotEmpty
    @Valid
    private List<CalculoItemRequestDTO> calculos;

    @Getter
    @Setter
    public static class CalculoItemRequestDTO {

        @NotNull
        private Integer consumo;
    }
}
