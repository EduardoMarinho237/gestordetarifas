package com.projetoras.gestordetarifas.application.calculo.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.projetoras.gestordetarifas.application.calculo.dto.request.CalculoLoteRequestDTO;
import com.projetoras.gestordetarifas.application.calculo.dto.request.CalculoRequestDTO;
import com.projetoras.gestordetarifas.application.calculo.dto.response.CalculoPersistidoResponseDTO;
import com.projetoras.gestordetarifas.application.calculo.dto.response.CalculoResultadoResponseDTO;
import com.projetoras.gestordetarifas.application.calculo.service.CalculoService;
import com.projetoras.gestordetarifas.application.common.response.ApiResponse;
import com.projetoras.gestordetarifas.application.common.response.PaginacaoResultado;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/calculos")
@RequiredArgsConstructor
public class CalculoController {

    private final CalculoService service;

    @PostMapping
    public ResponseEntity<ApiResponse<CalculoResultadoResponseDTO>> calcular(
            @Valid @RequestBody CalculoRequestDTO request) {

        CalculoResultadoResponseDTO response = service.calcular(request);

        return ResponseEntity.ok(
                ApiResponse.success("Cálculo realizado com sucesso", response)
        );
    }

    @PostMapping("/{uuidTabela}/simular")
    public ResponseEntity<ApiResponse<CalculoResultadoResponseDTO>> simular(
            @PathVariable UUID uuidTabela,
            @Valid @RequestBody CalculoRequestDTO request) {

        CalculoResultadoResponseDTO response = service.simular(uuidTabela, request);

        return ResponseEntity.ok(
                ApiResponse.success("Simulação realizada com sucesso", response)
        );
    }

    @PostMapping("/{categoria}/lote")
    public ResponseEntity<ApiResponse<List<CalculoResultadoResponseDTO>>> calcularEmLote(
            @PathVariable String categoria,
            @Valid @RequestBody CalculoLoteRequestDTO request) {

        List<CalculoResultadoResponseDTO> response = service.calcularEmLote(categoria, request);

        return ResponseEntity.ok(
                ApiResponse.success("Cálculos em massa realizados com sucesso", response)
        );
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<CalculoPersistidoResponseDTO>>> listar(
            @RequestParam(required = false) Integer offset,
            @RequestParam(required = false) Integer limit,
            @RequestParam(required = false) String categoria) {

        if (offset != null && limit != null) {
            PaginacaoResultado<CalculoPersistidoResponseDTO> resultado;
            if (categoria != null && !categoria.trim().isEmpty()) {
                resultado = service.listarCalculosPorCategoria(offset, limit, categoria);
            } else {
                resultado = service.listarCalculos(offset, limit);
            }
            return ResponseEntity.ok(
                    ApiResponse.paginated(
                            "Cálculos consultados com sucesso",
                            resultado.getDados(),
                            resultado.getPagination()
                    )
            );
        } else {
            List<CalculoPersistidoResponseDTO> dados;
            if (categoria != null && !categoria.trim().isEmpty()) {
                dados = service.listarTodosCalculosPorCategoria(categoria);
            } else {
                dados = service.listarTodosCalculos();
            }
            return ResponseEntity.ok(
                    ApiResponse.success("Cálculos consultados com sucesso", dados)
            );
        }
    }

    @GetMapping("/{uuid}")
    public ResponseEntity<ApiResponse<CalculoPersistidoResponseDTO>> buscarPorUuid(
            @PathVariable UUID uuid) {

        CalculoPersistidoResponseDTO response = service.buscarPorUuid(uuid);

        return ResponseEntity.ok(
                ApiResponse.success("Cálculo encontrado", response)
        );
    }
}
