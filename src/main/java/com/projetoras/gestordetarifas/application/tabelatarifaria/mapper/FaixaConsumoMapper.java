package com.projetoras.gestordetarifas.application.tabelatarifaria.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import com.projetoras.gestordetarifas.application.tabelatarifaria.dto.request.FaixaConsumoRequestDTO;
import com.projetoras.gestordetarifas.application.tabelatarifaria.dto.response.FaixaConsumoResponseDTO;
import com.projetoras.gestordetarifas.application.tabelatarifaria.entity.FaixaConsumo;

@Mapper(componentModel = "spring")
public interface FaixaConsumoMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "categoriaTarifa", ignore = true)
    @Mapping(target = "visivel", constant = "true")
    @Mapping(target = "deletadoEm", ignore = true)
    @Mapping(target = "atualizadoEm", ignore = true)
    FaixaConsumo toEntity(FaixaConsumoRequestDTO dto);

    FaixaConsumoResponseDTO toResponseDTO(FaixaConsumo entity);
}
