package com.projetoras.gestordetarifas.infrastructure.converter;

import org.springframework.core.convert.converter.Converter;
import org.springframework.stereotype.Component;

import com.projetoras.gestordetarifas.domain.enums.CategoriaEnum;
import com.projetoras.gestordetarifas.domain.enums.CategoriaEnumUtil;

@Component
public class StringToCategoriaEnumConverter implements Converter<String, CategoriaEnum> {

    @Override
    public CategoriaEnum convert(String source) {
        if (source == null || source.trim().isEmpty()) {
            return null;
        }
        return CategoriaEnumUtil.fromString(source);
    }
}
