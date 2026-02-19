package com.projetoras.gestordetarifas.application.tabelatarifaria.service;

import java.util.List;
import java.util.UUID;

import com.projetoras.gestordetarifas.application.common.response.PaginacaoResultado;
import com.projetoras.gestordetarifas.application.tabelatarifaria.dto.request.AtualizarTabelaTarifariaRequestDTO;
import com.projetoras.gestordetarifas.application.tabelatarifaria.dto.request.CadastroLoteRequestDTO;
import com.projetoras.gestordetarifas.application.tabelatarifaria.dto.request.CriarTabelaTarifariaRequestDTO;
import com.projetoras.gestordetarifas.application.tabelatarifaria.dto.request.PatchTabelaTarifariaRequestDTO;
import com.projetoras.gestordetarifas.application.tabelatarifaria.dto.response.TabelaTarifariaResponseDTO;
import com.projetoras.gestordetarifas.application.tabelatarifaria.dto.response.TabelaTarifariaResumidaResponseDTO;

public interface TabelaTarifariaService {

    TabelaTarifariaResponseDTO criar(CriarTabelaTarifariaRequestDTO request);

    List<TabelaTarifariaResponseDTO> criarEmLote(CadastroLoteRequestDTO request);

    PaginacaoResultado<TabelaTarifariaResponseDTO> listar(Integer offset, Integer limit, String categoria);

    List<TabelaTarifariaResponseDTO> listar(String categoria);

    List<TabelaTarifariaResponseDTO> listarTodos(String categoria);

    TabelaTarifariaResponseDTO buscarPorUuid(UUID uuid);

    TabelaTarifariaResponseDTO atualizarCompleto(UUID uuid, AtualizarTabelaTarifariaRequestDTO request);

    TabelaTarifariaResponseDTO atualizarParcial(UUID uuid, PatchTabelaTarifariaRequestDTO request);

    void deletar(UUID uuid);

    List<TabelaTarifariaResponseDTO> listarVigente(String categoria);

    PaginacaoResultado<TabelaTarifariaResponseDTO> listarVigente(Integer offset, Integer limit, String categoria);

    List<TabelaTarifariaResponseDTO> listarPassadas(String categoria);

    PaginacaoResultado<TabelaTarifariaResponseDTO> listarPassadas(Integer offset, Integer limit, String categoria);

    List<TabelaTarifariaResponseDTO> listarFuturas(String categoria);

    PaginacaoResultado<TabelaTarifariaResponseDTO> listarFuturas(Integer offset, Integer limit, String categoria);

    List<TabelaTarifariaResumidaResponseDTO> listarResumidoPorCategoria(String categoria);

    PaginacaoResultado<TabelaTarifariaResumidaResponseDTO> listarResumidoPorCategoria(Integer offset, Integer limit, String categoria);

    List<TabelaTarifariaResumidaResponseDTO> listarVigenteResumidoPorCategoria(String categoria);

    PaginacaoResultado<TabelaTarifariaResumidaResponseDTO> listarVigenteResumidoPorCategoria(Integer offset, Integer limit, String categoria);

    List<TabelaTarifariaResumidaResponseDTO> listarPassadasResumidoPorCategoria(String categoria);

    PaginacaoResultado<TabelaTarifariaResumidaResponseDTO> listarPassadasResumidoPorCategoria(Integer offset, Integer limit, String categoria);

    List<TabelaTarifariaResumidaResponseDTO> listarFuturasResumidoPorCategoria(String categoria);

    PaginacaoResultado<TabelaTarifariaResumidaResponseDTO> listarFuturasResumidoPorCategoria(Integer offset, Integer limit, String categoria);

    default List<TabelaTarifariaResponseDTO> listarVigente() {
        return listarVigente(null);
    }

    default List<TabelaTarifariaResponseDTO> listarPassadas() {
        return listarPassadas(null);
    }

    default List<TabelaTarifariaResponseDTO> listarFuturas() {
        return listarFuturas(null);
    }
}

