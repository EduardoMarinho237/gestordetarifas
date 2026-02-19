package com.projetoras.gestordetarifas.application.tabelatarifaria.validator;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.springframework.stereotype.Component;

import com.projetoras.gestordetarifas.application.tabelatarifaria.dto.request.CategoriaTarifaRequestDTO;
import com.projetoras.gestordetarifas.domain.enums.CategoriaEnum;
import com.projetoras.gestordetarifas.infrastructure.exception.ValidacaoException;

@Component
public class CategoriaTarifaValidator {

    public void validar(List<CategoriaTarifaRequestDTO> categorias) {
        List<String> erros = new ArrayList<>();

        if (categorias == null || categorias.isEmpty()) {
            erros.add("É obrigatório informar ao menos uma categoria");
        } else {
            Set<CategoriaEnum> categoriasInformadas = new HashSet<>();

            for (CategoriaTarifaRequestDTO categoria : categorias) {
                if (categoria.getCategoria() == null) {
                    erros.add("Categoria não pode ser nula");
                } else if (!categoriasInformadas.add(categoria.getCategoria())) {
                    erros.add("Categoria duplicada: " + categoria.getCategoria());
                }

                if (categoria.getFaixas() == null || categoria.getFaixas().isEmpty()) {
                    erros.add("A categoria " + categoria.getCategoria() + " deve possuir ao menos uma faixa");
                }
            }
        }

        if (!erros.isEmpty()) {
            throw new ValidacaoException(String.join(", ", erros));
        }
    }
}
