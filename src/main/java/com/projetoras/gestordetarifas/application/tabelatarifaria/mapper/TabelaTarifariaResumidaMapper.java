package com.projetoras.gestordetarifas.application.tabelatarifaria.mapper;

import java.util.List;

import org.springframework.stereotype.Component;

import com.projetoras.gestordetarifas.application.tabelatarifaria.dto.response.TabelaTarifariaResumidaResponseDTO;
import com.projetoras.gestordetarifas.application.tabelatarifaria.entity.CategoriaTarifa;
import com.projetoras.gestordetarifas.application.tabelatarifaria.entity.FaixaConsumo;
import com.projetoras.gestordetarifas.application.tabelatarifaria.entity.TabelaTarifaria;
import com.projetoras.gestordetarifas.domain.enums.CategoriaEnum;

@Component
public class TabelaTarifariaResumidaMapper {

    public TabelaTarifariaResumidaResponseDTO toResumidoDTO(TabelaTarifaria tabela, CategoriaEnum categoriaFiltrada) {
        CategoriaTarifa categoriaTarifa = tabela.getCategorias().stream()
                .filter(c -> c.getCategoria().equals(categoriaFiltrada))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Categoria não encontrada na tabela"));

        List<TabelaTarifariaResumidaResponseDTO.FaixaConsumoResumidaResponseDTO> faixasDTO = 
                categoriaTarifa.getFaixas().stream()
                        .filter(f -> Boolean.TRUE.equals(f.getVisivel()))
                        .map(this::toFaixaResumidaDTO)
                        .toList();

        return TabelaTarifariaResumidaResponseDTO.builder()
                .uuid(tabela.getUuid())
                .nome(tabela.getNome())
                .vigenciaInicio(tabela.getVigenciaInicio())
                .vigenciaFim(tabela.getVigenciaFim())
                .categoria(categoriaFiltrada)
                .faixas(faixasDTO)
                .build();
    }

    private TabelaTarifariaResumidaResponseDTO.FaixaConsumoResumidaResponseDTO toFaixaResumidaDTO(FaixaConsumo faixa) {
        return TabelaTarifariaResumidaResponseDTO.FaixaConsumoResumidaResponseDTO.builder()
                .inicio(faixa.getInicio())
                .fim(faixa.getFim())
                .valorUnitario(faixa.getValorUnitario())
                .build();
    }
}
