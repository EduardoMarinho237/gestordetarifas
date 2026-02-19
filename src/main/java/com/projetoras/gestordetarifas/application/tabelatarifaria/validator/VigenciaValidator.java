package com.projetoras.gestordetarifas.application.tabelatarifaria.validator;

import java.time.LocalDate;

import com.projetoras.gestordetarifas.domain.enums.CategoriaEnum;
import com.projetoras.gestordetarifas.domain.enums.CategoriaEnumUtil;

public class VigenciaValidator {

    public static void validarVigenciaInicio(LocalDate vigenciaInicio) {
        LocalDate dataMinima = LocalDate.now().plusDays(1);

        if (vigenciaInicio.isBefore(dataMinima)) {
            throw new IllegalArgumentException(
                "Vigência deve ser no mínimo amanhã. Data mínima permitida: " + dataMinima
            );
        }
    }

    public static void validarCategoria(String categoria) {
        CategoriaEnumUtil.fromString(categoria); // Lança exceção se for inválida
    }
}
