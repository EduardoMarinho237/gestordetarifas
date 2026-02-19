package com.projetoras.gestordetarifas.domain.enums;

import java.io.IOException;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.exc.InvalidFormatException;

public class CategoriaEnumDeserializer extends JsonDeserializer<CategoriaEnum> {

    @Override
    public CategoriaEnum deserialize(JsonParser p, DeserializationContext ctxt) 
            throws IOException, JsonProcessingException {
        
        String value = p.getText();
        if (value == null || value.trim().isEmpty()) {
            return null;
        }
        
        // Tenta converter usando case-insensitive
        for (CategoriaEnum categoria : CategoriaEnum.values()) {
            if (categoria.name().equalsIgnoreCase(value.trim())) {
                return categoria;
            }
        }
        
        // Se não encontrar, lança exceção com mensagem customizada
        throw new InvalidFormatException(
            p, 
            "Valor '" + value + "' inválido para o campo. Valores aceitos: " + 
            java.util.Arrays.toString(CategoriaEnum.values()), 
            value,
            String.class
        );
    }
}
