package com.projetoras.gestordetarifas.application.common.pagination;

import java.util.List;
import java.util.function.Function;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.projetoras.gestordetarifas.application.common.response.PaginacaoDTO;
import com.projetoras.gestordetarifas.application.common.response.PaginacaoResultado;

public class PaginacaoHelper {

    public static <T, R> PaginacaoResultado<R> criarPaginacaoResultado(
            Page<T> page, 
            Integer offset, 
            Integer limit, 
            Function<T, R> mapper) {
        
        List<R> dados = page.getContent()
                .stream()
                .map(mapper)
                .toList();

        PaginacaoDTO pagination = PaginacaoDTO.builder()
                .offset(offset != null ? offset : 0)
                .limit(limit != null ? limit : 10)
                .returnedQuantity(dados.size())
                .totalRecords(page.getTotalElements())
                .build();

        return PaginacaoResultado.<R>builder()
                .dados(dados)
                .pagination(pagination)
                .build();
    }

    public static <T> PaginacaoResultado<T> criarPaginacaoResultado(
            List<T> dados, 
            Integer offset, 
            Integer limit, 
            Long totalRegistros) {
        
        PaginacaoDTO pagination = PaginacaoDTO.builder()
                .offset(offset != null ? offset : 0)
                .limit(limit != null ? limit : 10)
                .returnedQuantity(dados.size())
                .totalRecords(totalRegistros)
                .build();

        return PaginacaoResultado.<T>builder()
                .dados(dados)
                .pagination(pagination)
                .build();
    }

    public static Pageable criarPageable(Integer offset, Integer limit, org.springframework.data.domain.Sort sort) {
        long offsetValidado = offset != null ? offset.longValue() : 0L;
        int limitValidado = limit != null ? limit : 10;
        
        if (offsetValidado < 0) {
            throw new IllegalArgumentException("Offset deve ser maior ou igual a 0");
        }
        if (limitValidado < 1) {
            throw new IllegalArgumentException("Limite deve ser maior ou igual a 1");
        }
        
        return new OffsetBasedPageRequest(offsetValidado, limitValidado, sort);
    }

    public static Pageable criarPageable(Integer offset, Integer limit) {
        return criarPageable(offset, limit, org.springframework.data.domain.Sort.unsorted());
    }
}
