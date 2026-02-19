package com.projetoras.gestordetarifas.application.tabelatarifaria.util;

import com.projetoras.gestordetarifas.domain.enums.CategoriaEnum;
import com.projetoras.gestordetarifas.domain.enums.CategoriaEnumUtil;
import com.projetoras.gestordetarifas.infrastructure.exception.ValidacaoException;

public final class CategoriaValidator {

    private CategoriaValidator() {
        // Utilitária - não deve ser instanciada
    }

    public static CategoriaEnum validarCategoria(String categoria) {
        try {
            return CategoriaEnumUtil.fromString(categoria);
        } catch (IllegalArgumentException e) {
            throw new ValidacaoException("Categoria inválida: " + categoria);
        }
    }
}
