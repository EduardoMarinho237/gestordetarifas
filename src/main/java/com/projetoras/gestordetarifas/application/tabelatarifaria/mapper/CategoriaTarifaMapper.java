package com.projetoras.gestordetarifas.application.tabelatarifaria.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

import com.projetoras.gestordetarifas.application.tabelatarifaria.dto.request.CategoriaTarifaRequestDTO;
import com.projetoras.gestordetarifas.application.tabelatarifaria.dto.response.CategoriaTarifaResponseDTO;
import com.projetoras.gestordetarifas.application.tabelatarifaria.entity.CategoriaTarifa;
import com.projetoras.gestordetarifas.application.tabelatarifaria.entity.TabelaTarifaria;

@Mapper(componentModel = "spring", uses = {FaixaConsumoMapper.class})
public interface CategoriaTarifaMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "tabelaTarifaria", ignore = true)
    @Mapping(target = "atualizadoEm", ignore = true)
    CategoriaTarifa toEntity(CategoriaTarifaRequestDTO dto);

    CategoriaTarifaResponseDTO toResponseDTO(CategoriaTarifa entity);

    default void setTabelaTarifaria(CategoriaTarifa categoria, TabelaTarifaria tabela) {
        if (categoria != null) {
            categoria.setTabelaTarifaria(tabela);
        }
    }
}

