package com.projetoras.gestordetarifas.application.tabelatarifaria.service;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import com.projetoras.gestordetarifas.application.common.pagination.PaginacaoHelper;
import com.projetoras.gestordetarifas.application.common.response.PaginacaoResultado;
import com.projetoras.gestordetarifas.application.tabelatarifaria.dto.response.TabelaTarifariaResponseDTO;
import com.projetoras.gestordetarifas.application.tabelatarifaria.dto.response.TabelaTarifariaResumidaResponseDTO;
import com.projetoras.gestordetarifas.application.tabelatarifaria.mapper.TabelaTarifariaMapper;
import com.projetoras.gestordetarifas.application.tabelatarifaria.mapper.TabelaTarifariaResumidaMapper;
import com.projetoras.gestordetarifas.application.tabelatarifaria.repository.TabelaTarifariaRepository;
import com.projetoras.gestordetarifas.application.tabelatarifaria.util.CategoriaValidator;
import com.projetoras.gestordetarifas.domain.enums.CategoriaEnum;
import com.projetoras.gestordetarifas.application.tabelatarifaria.entity.TabelaTarifaria;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class TabelaTarifariaConsultaService {

    private final TabelaTarifariaRepository tabelaTarifariaRepository;
    private final TabelaTarifariaMapper tabelaTarifariaMapper;
    private final TabelaTarifariaResumidaMapper tabelaTarifariaResumidaMapper;

    public PaginacaoResultado<TabelaTarifariaResponseDTO> listar(Integer offset, Integer limit, String categoria) {
        Pageable pageable = PaginacaoHelper.criarPageable(offset, limit, Sort.by("vigenciaInicio").descending());

        Page<TabelaTarifaria> page;
        if (categoria != null && !categoria.trim().isEmpty()) {
            CategoriaEnum categoriaEnum = CategoriaValidator.validarCategoria(categoria);
            page = tabelaTarifariaRepository.findAllPorCategoria(categoriaEnum, pageable);
        } else {
            page = tabelaTarifariaRepository.findAllByVisivelTrue(pageable);
        }

        return PaginacaoHelper.criarPaginacaoResultado(page, offset, limit, tabelaTarifariaMapper::toResponseDTO);
    }

    public List<TabelaTarifariaResponseDTO> listar(String categoria) {
        return listarTodos(categoria);
    }

    public List<TabelaTarifariaResponseDTO> listarTodos(String categoria) {
        List<TabelaTarifaria> entities;
        if (categoria != null && !categoria.trim().isEmpty()) {
            CategoriaEnum categoriaEnum = CategoriaValidator.validarCategoria(categoria);
            entities = tabelaTarifariaRepository.findAllPorCategoria(categoriaEnum);
        } else {
            entities = tabelaTarifariaRepository.findAllByVisivelTrue(Sort.by("vigenciaInicio").descending());
        }

        return entities.stream()
                .map(tabelaTarifariaMapper::toResponseDTO)
                .toList();
    }

    public List<TabelaTarifariaResponseDTO> listarVigente(String categoria) {
        LocalDate hoje = LocalDate.now();
        List<TabelaTarifaria> entities;
        if (categoria != null && !categoria.trim().isEmpty()) {
            CategoriaEnum categoriaEnum = CategoriaValidator.validarCategoria(categoria);
            entities = tabelaTarifariaRepository.findTabelasVigentesPorCategoria(hoje, categoriaEnum);
        } else {
            entities = tabelaTarifariaRepository.findTabelasVigentes(hoje);
        }

        return entities.stream()
                .map(tabelaTarifariaMapper::toResponseDTO)
                .toList();
    }

    public PaginacaoResultado<TabelaTarifariaResponseDTO> listarVigente(Integer offset, Integer limit, String categoria) {
        LocalDate hoje = LocalDate.now();
        Pageable pageable = PaginacaoHelper.criarPageable(offset, limit, Sort.by("vigenciaInicio").descending());

        Page<TabelaTarifaria> page;
        if (categoria != null && !categoria.trim().isEmpty()) {
            CategoriaEnum categoriaEnum = CategoriaValidator.validarCategoria(categoria);
            page = tabelaTarifariaRepository.findTabelasVigentesPorCategoria(hoje, categoriaEnum, pageable);
        } else {
            page = tabelaTarifariaRepository.findTabelasVigentes(hoje, pageable);
        }

        return PaginacaoHelper.criarPaginacaoResultado(page, offset, limit, tabelaTarifariaMapper::toResponseDTO);
    }

    public List<TabelaTarifariaResponseDTO> listarPassadas(String categoria) {
        LocalDate hoje = LocalDate.now();
        List<TabelaTarifaria> entities;
        if (categoria != null && !categoria.trim().isEmpty()) {
            CategoriaEnum categoriaEnum = CategoriaValidator.validarCategoria(categoria);
            entities = tabelaTarifariaRepository.findTabelasPassadasPorCategoria(hoje, categoriaEnum);
        } else {
            entities = tabelaTarifariaRepository.findTabelasPassadas(hoje);
        }

        return entities.stream()
                .map(tabelaTarifariaMapper::toResponseDTO)
                .toList();
    }

    public PaginacaoResultado<TabelaTarifariaResponseDTO> listarPassadas(Integer offset, Integer limit, String categoria) {
        LocalDate hoje = LocalDate.now();
        Pageable pageable = PaginacaoHelper.criarPageable(offset, limit, Sort.by("vigenciaFim").descending());

        Page<TabelaTarifaria> page;
        if (categoria != null && !categoria.trim().isEmpty()) {
            CategoriaEnum categoriaEnum = CategoriaValidator.validarCategoria(categoria);
            page = tabelaTarifariaRepository.findTabelasPassadasPorCategoria(hoje, categoriaEnum, pageable);
        } else {
            page = tabelaTarifariaRepository.findTabelasPassadas(hoje, pageable);
        }

        return PaginacaoHelper.criarPaginacaoResultado(page, offset, limit, tabelaTarifariaMapper::toResponseDTO);
    }

    public List<TabelaTarifariaResponseDTO> listarFuturas(String categoria) {
        LocalDate hoje = LocalDate.now();
        List<TabelaTarifaria> entities;
        if (categoria != null && !categoria.trim().isEmpty()) {
            CategoriaEnum categoriaEnum = CategoriaValidator.validarCategoria(categoria);
            entities = tabelaTarifariaRepository.findTabelasFuturasPorCategoria(hoje, categoriaEnum);
        } else {
            entities = tabelaTarifariaRepository.findTabelasFuturas(hoje);
        }

        return entities.stream()
                .map(tabelaTarifariaMapper::toResponseDTO)
                .toList();
    }

    public PaginacaoResultado<TabelaTarifariaResponseDTO> listarFuturas(Integer offset, Integer limit, String categoria) {
        LocalDate hoje = LocalDate.now();
        Pageable pageable = PaginacaoHelper.criarPageable(offset, limit, Sort.by("vigenciaInicio").ascending());

        Page<TabelaTarifaria> page;
        if (categoria != null && !categoria.trim().isEmpty()) {
            CategoriaEnum categoriaEnum = CategoriaValidator.validarCategoria(categoria);
            page = tabelaTarifariaRepository.findTabelasFuturasPorCategoria(hoje, categoriaEnum, pageable);
        } else {
            page = tabelaTarifariaRepository.findTabelasFuturas(hoje, pageable);
        }

        return PaginacaoHelper.criarPaginacaoResultado(page, offset, limit, tabelaTarifariaMapper::toResponseDTO);
    }

    public List<TabelaTarifariaResumidaResponseDTO> listarResumidoPorCategoria(String categoria) {
        CategoriaEnum categoriaEnum = CategoriaValidator.validarCategoria(categoria);
        List<TabelaTarifaria> tabelas = tabelaTarifariaRepository.findAllPorCategoria(categoriaEnum);

        return tabelas.stream()
                .map(tabela -> tabelaTarifariaResumidaMapper.toResumidoDTO(tabela, categoriaEnum))
                .toList();
    }

    public PaginacaoResultado<TabelaTarifariaResumidaResponseDTO> listarResumidoPorCategoria(Integer offset, Integer limit, String categoria) {
        CategoriaEnum categoriaEnum = CategoriaValidator.validarCategoria(categoria);
        Pageable pageable = PaginacaoHelper.criarPageable(offset, limit, Sort.by("vigenciaInicio").descending());
        Page<TabelaTarifaria> page = tabelaTarifariaRepository.findAllPorCategoria(categoriaEnum, pageable);

        return PaginacaoHelper.criarPaginacaoResultado(page, offset, limit, tabela -> tabelaTarifariaResumidaMapper.toResumidoDTO(tabela, categoriaEnum));
    }

    public List<TabelaTarifariaResumidaResponseDTO> listarVigenteResumidoPorCategoria(String categoria) {
        CategoriaEnum categoriaEnum = CategoriaValidator.validarCategoria(categoria);
        LocalDate hoje = LocalDate.now();
        List<TabelaTarifaria> tabelas = tabelaTarifariaRepository.findTabelasVigentesPorCategoria(hoje, categoriaEnum);

        return tabelas.stream()
                .map(tabela -> tabelaTarifariaResumidaMapper.toResumidoDTO(tabela, categoriaEnum))
                .toList();
    }

    public PaginacaoResultado<TabelaTarifariaResumidaResponseDTO> listarVigenteResumidoPorCategoria(Integer offset, Integer limit, String categoria) {
        CategoriaEnum categoriaEnum = CategoriaValidator.validarCategoria(categoria);
        LocalDate hoje = LocalDate.now();
        Pageable pageable = PaginacaoHelper.criarPageable(offset, limit, Sort.by("vigenciaInicio").descending());
        Page<TabelaTarifaria> page = tabelaTarifariaRepository.findTabelasVigentesPorCategoria(hoje, categoriaEnum, pageable);

        return PaginacaoHelper.criarPaginacaoResultado(page, offset, limit, tabela -> tabelaTarifariaResumidaMapper.toResumidoDTO(tabela, categoriaEnum));
    }

    public List<TabelaTarifariaResumidaResponseDTO> listarPassadasResumidoPorCategoria(String categoria) {
        CategoriaEnum categoriaEnum = CategoriaValidator.validarCategoria(categoria);
        LocalDate hoje = LocalDate.now();
        List<TabelaTarifaria> tabelas = tabelaTarifariaRepository.findTabelasPassadasPorCategoria(hoje, categoriaEnum);

        return tabelas.stream()
                .map(tabela -> tabelaTarifariaResumidaMapper.toResumidoDTO(tabela, categoriaEnum))
                .toList();
    }

    public PaginacaoResultado<TabelaTarifariaResumidaResponseDTO> listarPassadasResumidoPorCategoria(Integer offset, Integer limit, String categoria) {
        CategoriaEnum categoriaEnum = CategoriaValidator.validarCategoria(categoria);
        LocalDate hoje = LocalDate.now();
        Pageable pageable = PaginacaoHelper.criarPageable(offset, limit, Sort.by("vigenciaFim").descending());
        Page<TabelaTarifaria> page = tabelaTarifariaRepository.findTabelasPassadasPorCategoria(hoje, categoriaEnum, pageable);

        return PaginacaoHelper.criarPaginacaoResultado(page, offset, limit, tabela -> tabelaTarifariaResumidaMapper.toResumidoDTO(tabela, categoriaEnum));
    }

    public List<TabelaTarifariaResumidaResponseDTO> listarFuturasResumidoPorCategoria(String categoria) {
        CategoriaEnum categoriaEnum = CategoriaValidator.validarCategoria(categoria);
        LocalDate hoje = LocalDate.now();
        List<TabelaTarifaria> tabelas = tabelaTarifariaRepository.findTabelasFuturasPorCategoria(hoje, categoriaEnum);

        return tabelas.stream()
                .map(tabela -> tabelaTarifariaResumidaMapper.toResumidoDTO(tabela, categoriaEnum))
                .toList();
    }

    public PaginacaoResultado<TabelaTarifariaResumidaResponseDTO> listarFuturasResumidoPorCategoria(Integer offset, Integer limit, String categoria) {
        CategoriaEnum categoriaEnum = CategoriaValidator.validarCategoria(categoria);
        LocalDate hoje = LocalDate.now();
        Pageable pageable = PaginacaoHelper.criarPageable(offset, limit, Sort.by("vigenciaInicio").ascending());
        Page<TabelaTarifaria> page = tabelaTarifariaRepository.findTabelasFuturasPorCategoria(hoje, categoriaEnum, pageable);

        return PaginacaoHelper.criarPaginacaoResultado(page, offset, limit, tabela -> tabelaTarifariaResumidaMapper.toResumidoDTO(tabela, categoriaEnum));
    }
}
