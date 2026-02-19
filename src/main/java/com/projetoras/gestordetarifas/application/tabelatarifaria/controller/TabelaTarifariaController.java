package com.projetoras.gestordetarifas.application.tabelatarifaria.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.projetoras.gestordetarifas.application.common.response.ApiResponse;
import com.projetoras.gestordetarifas.application.common.response.PaginacaoResultado;
import com.projetoras.gestordetarifas.application.tabelatarifaria.dto.request.AtualizarTabelaTarifariaRequestDTO;
import com.projetoras.gestordetarifas.application.tabelatarifaria.dto.request.CadastroLoteRequestDTO;
import com.projetoras.gestordetarifas.application.tabelatarifaria.dto.request.CriarTabelaTarifariaRequestDTO;
import com.projetoras.gestordetarifas.application.tabelatarifaria.dto.request.PatchTabelaTarifariaRequestDTO;
import com.projetoras.gestordetarifas.application.tabelatarifaria.dto.response.TabelaTarifariaResponseDTO;
import com.projetoras.gestordetarifas.application.tabelatarifaria.dto.response.TabelaTarifariaResumidaResponseDTO;
import com.projetoras.gestordetarifas.application.tabelatarifaria.service.TabelaTarifariaService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/tabelas-tarifarias")
@RequiredArgsConstructor
public class TabelaTarifariaController {

    private final TabelaTarifariaService service;

    @PostMapping
    public ResponseEntity<ApiResponse<TabelaTarifariaResponseDTO>> criar(
            @Valid @RequestBody CriarTabelaTarifariaRequestDTO request) {

        TabelaTarifariaResponseDTO response = service.criar(request);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Tabela tarifária criada com sucesso", response));
    }

    @PostMapping("/lote")
    public ResponseEntity<ApiResponse<List<TabelaTarifariaResponseDTO>>> criarEmLote(
            @Valid @RequestBody CadastroLoteRequestDTO request) {

        List<TabelaTarifariaResponseDTO> response = service.criarEmLote(request);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Tabelas tarifárias criadas em lote com sucesso", response));
    }

    @GetMapping
    public ResponseEntity<?> listar(
            @RequestParam(required = false) Integer offset,
            @RequestParam(required = false) Integer limit,
            @RequestParam(required = false) String categoria) {

        if (categoria != null && !categoria.trim().isEmpty()) {
            if (offset != null && limit != null) {
                PaginacaoResultado<TabelaTarifariaResumidaResponseDTO> resultado = 
                        service.listarResumidoPorCategoria(offset, limit, categoria);
                return ResponseEntity.ok(
                        ApiResponse.paginated(
                                "Consulta realizada com sucesso",
                                resultado.getDados(),
                                resultado.getPagination()));
            } else {
                List<TabelaTarifariaResumidaResponseDTO> resultado = 
                        service.listarResumidoPorCategoria(categoria);
                return ResponseEntity.ok(
                        ApiResponse.success(
                                "Consulta realizada com sucesso",
                                resultado));
            }
        } else {
            if (offset != null && limit != null) {
                PaginacaoResultado<TabelaTarifariaResponseDTO> resultado = service.listar(offset, limit, categoria);
                return ResponseEntity.ok(
                        ApiResponse.paginated(
                                "Consulta realizada com sucesso",
                                resultado.getDados(),
                                resultado.getPagination()));
            } else {
                List<TabelaTarifariaResponseDTO> resultado = service.listar(categoria);
                return ResponseEntity.ok(
                        ApiResponse.success(
                                "Consulta realizada com sucesso",
                                resultado));
            }
        }
    }

    @GetMapping("/vigente")
    public ResponseEntity<?> listarVigente(
            @RequestParam(required = false) Integer offset,
            @RequestParam(required = false) Integer limit,
            @RequestParam(required = false) String categoria) {

        if (categoria != null && !categoria.trim().isEmpty()) {
            if (offset != null && limit != null) {
                PaginacaoResultado<TabelaTarifariaResumidaResponseDTO> resultado = 
                        service.listarVigenteResumidoPorCategoria(offset, limit, categoria);
                return ResponseEntity.ok(
                        ApiResponse.paginated(
                                "Tabela vigente consultada com sucesso",
                                resultado.getDados(),
                                resultado.getPagination()
                        )
                );
            } else {
                List<TabelaTarifariaResumidaResponseDTO> dados = 
                        service.listarVigenteResumidoPorCategoria(categoria);
                return ResponseEntity.ok(
                        ApiResponse.success("Tabela vigente consultada com sucesso", dados)
                );
            }
        } else {
            if (offset != null && limit != null) {
                PaginacaoResultado<TabelaTarifariaResponseDTO> resultado = service.listarVigente(offset, limit, categoria);
                return ResponseEntity.ok(
                        ApiResponse.paginated(
                                "Tabela vigente consultada com sucesso",
                                resultado.getDados(),
                                resultado.getPagination()
                        )
                );
            } else {
                List<TabelaTarifariaResponseDTO> dados = service.listarVigente(categoria);
                return ResponseEntity.ok(
                        ApiResponse.success("Tabela vigente consultada com sucesso", dados)
                );
            }
        }
    }

    @GetMapping("/passadas")
    public ResponseEntity<?> listarPassadas(
            @RequestParam(required = false) Integer offset,
            @RequestParam(required = false) Integer limit,
            @RequestParam(required = false) String categoria) {

        if (categoria != null && !categoria.trim().isEmpty()) {
            if (offset != null && limit != null) {
                PaginacaoResultado<TabelaTarifariaResumidaResponseDTO> resultado = 
                        service.listarPassadasResumidoPorCategoria(offset, limit, categoria);
                return ResponseEntity.ok(
                        ApiResponse.paginated(
                                "Tabelas passadas consultadas com sucesso",
                                resultado.getDados(),
                                resultado.getPagination()
                        )
                );
            } else {
                List<TabelaTarifariaResumidaResponseDTO> dados = 
                        service.listarPassadasResumidoPorCategoria(categoria);
                return ResponseEntity.ok(
                        ApiResponse.success("Tabelas passadas consultadas com sucesso", dados)
                );
            }
        } else {
            if (offset != null && limit != null) {
                PaginacaoResultado<TabelaTarifariaResponseDTO> resultado = service.listarPassadas(offset, limit, categoria);
                return ResponseEntity.ok(
                        ApiResponse.paginated(
                                "Tabelas passadas consultadas com sucesso",
                                resultado.getDados(),
                                resultado.getPagination()
                        )
                );
            } else {
                List<TabelaTarifariaResponseDTO> dados = service.listarPassadas(categoria);
                return ResponseEntity.ok(
                        ApiResponse.success("Tabelas passadas consultadas com sucesso", dados)
                );
            }
        }
    }

    @GetMapping("/futuras")
    public ResponseEntity<?> listarFuturas(
            @RequestParam(required = false) Integer offset,
            @RequestParam(required = false) Integer limit,
            @RequestParam(required = false) String categoria) {

        if (categoria != null && !categoria.trim().isEmpty()) {
            if (offset != null && limit != null) {
                PaginacaoResultado<TabelaTarifariaResumidaResponseDTO> resultado = 
                        service.listarFuturasResumidoPorCategoria(offset, limit, categoria);
                return ResponseEntity.ok(
                        ApiResponse.paginated(
                                "Tabelas futuras consultadas com sucesso",
                                resultado.getDados(),
                                resultado.getPagination()
                        )
                );
            } else {
                List<TabelaTarifariaResumidaResponseDTO> dados = 
                        service.listarFuturasResumidoPorCategoria(categoria);
                return ResponseEntity.ok(
                        ApiResponse.success("Tabelas futuras consultadas com sucesso", dados)
                );
            }
        } else {
            if (offset != null && limit != null) {
                PaginacaoResultado<TabelaTarifariaResponseDTO> resultado = service.listarFuturas(offset, limit, categoria);
                return ResponseEntity.ok(
                        ApiResponse.paginated(
                                "Tabelas futuras consultadas com sucesso",
                                resultado.getDados(),
                                resultado.getPagination()
                        )
                );
            } else {
                List<TabelaTarifariaResponseDTO> dados = service.listarFuturas(categoria);
                return ResponseEntity.ok(
                        ApiResponse.success("Tabelas futuras consultadas com sucesso", dados)
                );
            }
        }
    }

    @GetMapping("/{uuid}")
    public ResponseEntity<ApiResponse<TabelaTarifariaResponseDTO>> buscarPorId(
            @PathVariable UUID uuid) {

        TabelaTarifariaResponseDTO response = service.buscarPorUuid(uuid);

        return ResponseEntity.ok(
                ApiResponse.success("Tabela encontrada", response)
        );
    }

    @PutMapping("/{uuid}")
    public ResponseEntity<ApiResponse<TabelaTarifariaResponseDTO>> atualizarCompleto(
            @PathVariable UUID uuid,
            @Valid @RequestBody AtualizarTabelaTarifariaRequestDTO request) {

        TabelaTarifariaResponseDTO response = service.atualizarCompleto(uuid, request);

        return ResponseEntity.ok(
                ApiResponse.success("Tabela tarifária atualizada com sucesso", response)
        );
    }

    @PatchMapping("/{uuid}")
    public ResponseEntity<ApiResponse<TabelaTarifariaResponseDTO>> atualizarParcial(
            @PathVariable UUID uuid,
            @Valid @RequestBody PatchTabelaTarifariaRequestDTO request) {

        TabelaTarifariaResponseDTO response = service.atualizarParcial(uuid, request);

        return ResponseEntity.ok(
                ApiResponse.success("Tabela tarifária atualizada parcialmente", response)
        );
    }

    @DeleteMapping("/{uuid}")
    public ResponseEntity<ApiResponse<Void>> deletar(@PathVariable UUID uuid) {

        service.deletar(uuid);

        return ResponseEntity.ok(
                ApiResponse.success("Tabela tarifária removida com sucesso", null)
        );
    }
}
