package com.projetoras.gestordetarifas.domain.enums;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;

@JsonDeserialize(using = CategoriaEnumDeserializer.class)
public enum CategoriaEnum {
    COMERCIAL,
    INDUSTRIAL,
    PARTICULAR,
    PUBLICO
}
