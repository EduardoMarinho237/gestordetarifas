package com.projetoras.gestordetarifas.application.tabelatarifaria.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

import com.projetoras.gestordetarifas.application.tabelatarifaria.dto.request.AtualizarTabelaTarifariaRequestDTO;
import com.projetoras.gestordetarifas.application.tabelatarifaria.dto.request.CriarTabelaTarifariaRequestDTO;
import com.projetoras.gestordetarifas.application.tabelatarifaria.dto.request.PatchTabelaTarifariaRequestDTO;
import com.projetoras.gestordetarifas.application.tabelatarifaria.dto.response.TabelaTarifariaResponseDTO;
import com.projetoras.gestordetarifas.application.tabelatarifaria.entity.TabelaTarifaria;

@Mapper(componentModel = "spring", uses = {CategoriaTarifaMapper.class}, nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface TabelaTarifariaMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "uuid", ignore = true)
    @Mapping(target = "visivel", ignore = true)
    @Mapping(target = "deletadoEm", ignore = true)
    @Mapping(target = "atualizadoEm", ignore = true)
    TabelaTarifaria toEntity(CriarTabelaTarifariaRequestDTO dto);

    TabelaTarifariaResponseDTO toResponseDTO(TabelaTarifaria entity);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "uuid", ignore = true)
    @Mapping(target = "visivel", ignore = true)
    @Mapping(target = "deletadoEm", ignore = true)
    @Mapping(target = "atualizadoEm", ignore = true)
    void updateEntity(@MappingTarget TabelaTarifaria entity, AtualizarTabelaTarifariaRequestDTO dto);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "uuid", ignore = true)
    @Mapping(target = "visivel", ignore = true)
    @Mapping(target = "deletadoEm", ignore = true)
    @Mapping(target = "atualizadoEm", ignore = true)
    @Mapping(target = "categorias", ignore = true)
    void patchEntity(@MappingTarget TabelaTarifaria entity, PatchTabelaTarifariaRequestDTO dto);
}
