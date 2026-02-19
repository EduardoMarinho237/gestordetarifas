package com.projetoras.gestordetarifas.application.calculo.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CalculoRequestDTO {

    @NotBlank
    private String categoria;

    @NotNull
    private Integer consumo;
}
