package com.projetoras.gestordetarifas.domain.enums;

import com.projetoras.gestordetarifas.infrastructure.exception.ValidacaoException;

public final class CategoriaEnumUtil {

    private CategoriaEnumUtil() {
        // Utilitário - não deve ser instanciado
    }

    public static CategoriaEnum fromString(String categoria) {
        if (categoria == null || categoria.trim().isEmpty()) {
            throw new ValidacaoException("Categoria é obrigatória");
        }

        try {
            for (CategoriaEnum cat : CategoriaEnum.values()) {
                if (cat.name().equalsIgnoreCase(categoria.trim())) {
                    return cat;
                }
            }
            throw new ValidacaoException(
                "Categoria '" + categoria + "' não é suportada pelo sistema. " +
                "Categorias válidas: " + java.util.Arrays.toString(CategoriaEnum.values())
            );
        } catch (Exception e) {
            throw new ValidacaoException(
                "Categoria '" + categoria + "' não é suportada pelo sistema. " +
                "Categorias válidas: " + java.util.Arrays.toString(CategoriaEnum.values())
            );
        }
    }

    public static boolean isValid(String categoria) {
        if (categoria == null || categoria.trim().isEmpty()) {
            return false;
        }

        try {
            CategoriaEnum.valueOf(categoria.trim().toUpperCase());
            return true;
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    public static CategoriaEnum[] getValues() {
        return CategoriaEnum.values();
    }

    public static String toString(CategoriaEnum categoria) {
        return categoria != null ? categoria.name() : null;
    }
}
