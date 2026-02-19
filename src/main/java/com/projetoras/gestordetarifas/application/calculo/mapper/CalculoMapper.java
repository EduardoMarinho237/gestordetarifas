package com.projetoras.gestordetarifas.application.calculo.mapper;

import java.util.List;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

import com.projetoras.gestordetarifas.application.calculo.dto.response.CalculoPersistidoResponseDTO;
import com.projetoras.gestordetarifas.application.calculo.dto.response.CalculoResultadoResponseDTO;
import com.projetoras.gestordetarifas.application.calculo.dto.response.DetalheFaixaCalculoResponseDTO;
import com.projetoras.gestordetarifas.application.calculo.entity.Calculo;

@Mapper(componentModel = "spring")
public interface CalculoMapper {

    @Mapping(target = "consumoInformado", source = "responseDTO.consumoTotal")
    @Mapping(target = "categoria", source = "responseDTO.categoria", qualifiedByName = "enumToString")
    @Mapping(target = "tabelaTarifariaId", source = "tabelaTarifariaId")
    @Mapping(target = "tabelaTarifariaUuid", ignore = true)
    @Mapping(target = "uuid", ignore = true)
    @Mapping(target = "dataHoraCalculo", ignore = true)
    @Mapping(target = "detalhes", source = "responseDTO.detalhamento")
    @Mapping(target = "id", ignore = true)
    Calculo toEntity(CalculoResultadoResponseDTO responseDTO, Long tabelaTarifariaId);

    default CalculoPersistidoResponseDTO toPersistedResponseDTO(Calculo entity) {
        if (entity == null) {
            return null;
        }

        return CalculoPersistidoResponseDTO.builder()
                .uuid(entity.getUuid())
                .consumoInformado(entity.getConsumoInformado())
                .categoria(entity.getCategoria())
                .tabelaTarifariaUuid(entity.getTabelaTarifariaUuid())
                .dataHoraCalculo(entity.getDataHoraCalculo())
                .valorTotal(entity.getValorTotal())
                .detalhes(mapDetalhesEntity(entity.getDetalhes()))
                .build();
    }

    @Named("enumToString")
    default String enumToString(com.projetoras.gestordetarifas.domain.enums.CategoriaEnum categoria) {
        return categoria != null ? categoria.name() : null;
    }

    default List<Calculo.DetalheFaixaCalculo> mapDetalhes(List<CalculoResultadoResponseDTO.DetalhamentoFaixaDTO> detalhes) {
        if (detalhes == null) {
            return null;
        }
        return detalhes.stream()
                .map(this::mapDetalhe)
                .toList();
    }

    default Calculo.DetalheFaixaCalculo mapDetalhe(CalculoResultadoResponseDTO.DetalhamentoFaixaDTO detalhe) {
        if (detalhe == null) {
            return null;
        }
        return Calculo.DetalheFaixaCalculo.builder()
                .inicioFaixa(detalhe.getFaixa() != null ? detalhe.getFaixa().getInicio() : null)
                .fimFaixa(detalhe.getFaixa() != null ? detalhe.getFaixa().getFim() : null)
                .consumoNaFaixa(detalhe.getM3Cobrados())
                .valorUnitario(detalhe.getValorUnitario())
                .subtotal(detalhe.getSubtotal())
                .build();
    }

    default List<CalculoPersistidoResponseDTO.DetalheFaixaCalculoPersistidoResponseDTO> mapDetalhesEntity(
            List<Calculo.DetalheFaixaCalculo> detalhes) {
        if (detalhes == null) {
            return null;
        }
        return detalhes.stream()
                .map(this::mapDetalhe)
                .toList();
    }

    default CalculoPersistidoResponseDTO.DetalheFaixaCalculoPersistidoResponseDTO mapDetalhe(
            Calculo.DetalheFaixaCalculo detalhe) {
        if (detalhe == null) {
            return null;
        }
        CalculoPersistidoResponseDTO.DetalheFaixaCalculoPersistidoResponseDTO dto = new CalculoPersistidoResponseDTO.DetalheFaixaCalculoPersistidoResponseDTO();
        dto.setInicioFaixa(detalhe.getInicioFaixa());
        dto.setFimFaixa(detalhe.getFimFaixa());
        dto.setConsumoNaFaixa(detalhe.getConsumoNaFaixa());
        dto.setValorUnitario(detalhe.getValorUnitario());
        dto.setSubtotal(detalhe.getSubtotal());
        return dto;
    }
}
