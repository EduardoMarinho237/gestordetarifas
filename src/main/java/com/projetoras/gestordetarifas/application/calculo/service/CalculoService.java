package com.projetoras.gestordetarifas.application.calculo.service;

import java.util.List;
import java.util.UUID;

import com.projetoras.gestordetarifas.application.calculo.dto.request.CalculoLoteRequestDTO;
import com.projetoras.gestordetarifas.application.calculo.dto.request.CalculoRequestDTO;
import com.projetoras.gestordetarifas.application.calculo.dto.response.CalculoPersistidoResponseDTO;
import com.projetoras.gestordetarifas.application.calculo.dto.response.CalculoResultadoResponseDTO;
import com.projetoras.gestordetarifas.application.common.response.PaginacaoResultado;

public interface CalculoService {

    CalculoResultadoResponseDTO calcular(CalculoRequestDTO request);

    CalculoResultadoResponseDTO simular(UUID uuidTabela, CalculoRequestDTO request);

    List<CalculoResultadoResponseDTO> calcularEmLote(String categoria, CalculoLoteRequestDTO request);

    CalculoPersistidoResponseDTO buscarPorUuid(UUID uuid);

    PaginacaoResultado<CalculoPersistidoResponseDTO> listarCalculos(Integer offset, Integer limit);

    List<CalculoPersistidoResponseDTO> listarTodosCalculos();

    PaginacaoResultado<CalculoPersistidoResponseDTO> listarCalculosPorCategoria(Integer offset, Integer limit, String categoria);

    List<CalculoPersistidoResponseDTO> listarTodosCalculosPorCategoria(String categoria);
}
