package com.projetoras.gestordetarifas.application.calculo.validator;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.springframework.stereotype.Component;

import com.projetoras.gestordetarifas.application.calculo.dto.request.CalculoRequestDTO;
import com.projetoras.gestordetarifas.domain.enums.CategoriaEnum;
import com.projetoras.gestordetarifas.infrastructure.exception.ValidacaoException;

@Component
public class CalculoValidator {

    public void validar(CalculoRequestDTO request) {
        List<String> erros = new ArrayList<>();

        if (request.getCategoria() == null || request.getCategoria().trim().isEmpty()) {
            erros.add("Categoria É obrigatória");
        } else {
            try {
                CategoriaEnum.valueOf(request.getCategoria().toUpperCase());
            } catch (IllegalArgumentException e) {
                erros.add("Valor '" + request.getCategoria() + "' inválido para o campo categoria. Valores aceitos: " + 
                    Arrays.toString(CategoriaEnum.values()));
                if (!erros.isEmpty()) {
                    throw new ValidacaoException(String.join("; ", erros));
                }
                return;
            }
        }

        if (request.getConsumo() == null) {
            erros.add("Consumo É obrigatório");
        } else {
            if (request.getConsumo() < 0) {
                erros.add("Consumo deve ser maior ou igual a zero");
            }
            if (request.getConsumo() > 1000000) {
                erros.add("Consumo não pode exceder 1.000.000 m³");
            }
        }

        if (!erros.isEmpty()) {
            throw new ValidacaoException(String.join("; ", erros));
        }
    }
}
