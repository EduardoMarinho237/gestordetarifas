package com.projetoras.gestordetarifas.application.calculo.service;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.projetoras.gestordetarifas.application.calculo.dto.request.CalculoLoteRequestDTO;
import com.projetoras.gestordetarifas.application.calculo.dto.request.CalculoRequestDTO;
import com.projetoras.gestordetarifas.application.calculo.dto.response.CalculoPersistidoResponseDTO;
import com.projetoras.gestordetarifas.application.calculo.dto.response.CalculoResultadoResponseDTO;
import com.projetoras.gestordetarifas.application.calculo.entity.Calculo;
import com.projetoras.gestordetarifas.application.calculo.mapper.CalculoMapper;
import com.projetoras.gestordetarifas.application.calculo.repository.CalculoRepository;
import com.projetoras.gestordetarifas.application.calculo.validator.CalculoValidator;
import com.projetoras.gestordetarifas.application.common.pagination.PaginacaoHelper;
import com.projetoras.gestordetarifas.application.common.response.PaginacaoDTO;
import com.projetoras.gestordetarifas.application.common.response.PaginacaoResultado;
import com.projetoras.gestordetarifas.application.tabelatarifaria.entity.CategoriaTarifa;
import com.projetoras.gestordetarifas.application.tabelatarifaria.entity.FaixaConsumo;
import com.projetoras.gestordetarifas.application.tabelatarifaria.entity.TabelaTarifaria;
import com.projetoras.gestordetarifas.application.tabelatarifaria.repository.TabelaTarifariaRepository;
import com.projetoras.gestordetarifas.domain.enums.CategoriaEnum;
import com.projetoras.gestordetarifas.domain.enums.CategoriaEnumUtil;
import com.projetoras.gestordetarifas.infrastructure.exception.RecursoNaoEncontradoException;
import com.projetoras.gestordetarifas.infrastructure.exception.RegraNegocioException;
import com.projetoras.gestordetarifas.infrastructure.exception.ValidacaoException;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CalculoServiceImpl implements CalculoService {

    private static final MathContext MATH_CONTEXT = MathContext.DECIMAL64;
    private static final RoundingMode ROUNDING_MODE = RoundingMode.HALF_UP;

    private final TabelaTarifariaRepository tabelaTarifariaRepository;
    private final CalculoRepository calculoRepository;
    private final CalculoValidator calculoValidator;
    private final CalculoMapper calculoMapper;

    @Override
    public CalculoResultadoResponseDTO simular(UUID uuidTabela, CalculoRequestDTO request) {
        calculoValidator.validar(request);

        TabelaTarifaria tabela = tabelaTarifariaRepository.findByUuidAndVisivelTrue(uuidTabela)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Tabela tarifária não encontrada"));

        if (request.getConsumo() == 0) {
            return CalculoResultadoResponseDTO.builder()
                    .categoria(CategoriaEnum.valueOf(request.getCategoria().toUpperCase()))
                    .consumoTotal(0)
                    .valorTotal(BigDecimal.ZERO.setScale(2, ROUNDING_MODE))
                    .detalhamento(new ArrayList<>())
                    .build();
        } else {
            return realizarCalculoComTabela(request, tabela);
        }
    }

    @Override
    public CalculoResultadoResponseDTO calcular(CalculoRequestDTO request) {
        calculoValidator.validar(request);

        CalculoResultadoResponseDTO resultadoCalculo;
        
        if (request.getConsumo() == 0) {
            resultadoCalculo = CalculoResultadoResponseDTO.builder()
                    .categoria(CategoriaEnum.valueOf(request.getCategoria().toUpperCase()))
                    .consumoTotal(0)
                    .valorTotal(BigDecimal.ZERO.setScale(2, ROUNDING_MODE))
                    .detalhamento(new ArrayList<>())
                    .build();
        } else {
            resultadoCalculo = realizarCalculo(request);
        }

        CategoriaEnum categoriaEnum = CategoriaEnum.valueOf(request.getCategoria().toUpperCase());
        TabelaTarifaria tabela = encontrarTabelaVigente(categoriaEnum);
        
        Calculo calculoEntity;
        if (request.getConsumo() == 0) {
            calculoEntity = Calculo.builder()
                    .uuid(UUID.randomUUID())
                    .consumoInformado(0)
                    .categoria(categoriaEnum.name())
                    .tabelaTarifariaId(tabela.getId())
                    .tabelaTarifariaUuid(tabela.getUuid())
                    .dataHoraCalculo(Instant.now())
                    .valorTotal(BigDecimal.ZERO.setScale(2, ROUNDING_MODE))
                    .detalhes(new ArrayList<>())
                    .build();
        } else {
            calculoEntity = calculoMapper.toEntity(resultadoCalculo, tabela.getId());
            calculoEntity.setUuid(UUID.randomUUID());
            calculoEntity.setTabelaTarifariaUuid(tabela.getUuid());
            calculoEntity.setDataHoraCalculo(Instant.now());
        }
        
        calculoRepository.save(calculoEntity);

        return resultadoCalculo;
    }

    private CalculoResultadoResponseDTO realizarCalculoComTabela(CalculoRequestDTO request, TabelaTarifaria tabela) {
        CategoriaEnum categoriaEnum = CategoriaEnum.valueOf(request.getCategoria().toUpperCase());
        CategoriaTarifa categoria = tabela.getCategorias()
                .stream()
                .filter(c -> c.getCategoria().equals(categoriaEnum))
                .findFirst()
                .orElseThrow(() -> new RegraNegocioException("Categoria " + request.getCategoria() + 
                    " não encontrada na tabela " + tabela.getNome()));

        int consumoTotal = request.getConsumo();
        BigDecimal valorTotal = BigDecimal.ZERO;

        List<CalculoResultadoResponseDTO.DetalhamentoFaixaDTO> detalhamento = new ArrayList<>();

        List<FaixaConsumo> faixasOrdenadas = categoria.getFaixas()
                .stream()
                .filter(f -> Boolean.TRUE.equals(f.getVisivel()))
                .sorted(Comparator.comparing(FaixaConsumo::getInicio))
                .toList();

        for (FaixaConsumo faixa : faixasOrdenadas) {

            int inicio = faixa.getInicio();
            Integer fim = faixa.getFim();

            int limiteSuperior = (fim == null) ? consumoTotal : Math.min(consumoTotal, fim);
            int quantidadeNaFaixa = limiteSuperior - inicio + (inicio == 0 ? 0 : 1);
            quantidadeNaFaixa = Math.max(0, quantidadeNaFaixa);

            if (quantidadeNaFaixa <= 0) {
                continue;
            }

            BigDecimal subtotal = BigDecimal.valueOf(quantidadeNaFaixa)
                    .multiply(faixa.getValorUnitario(), MATH_CONTEXT)
                    .setScale(2, ROUNDING_MODE);
            valorTotal = valorTotal.add(subtotal);

            detalhamento.add(
                    CalculoResultadoResponseDTO.DetalhamentoFaixaDTO.builder()
                            .faixa(CalculoResultadoResponseDTO.FaixaDTO.builder()
                                    .inicio(inicio)
                                    .fim(fim)
                                    .build())
                            .m3Cobrados(quantidadeNaFaixa)
                            .valorUnitario(faixa.getValorUnitario())
                            .subtotal(subtotal)
                            .build()
            );
        }

        return CalculoResultadoResponseDTO.builder()
                .categoria(categoriaEnum)
                .consumoTotal(request.getConsumo())
                .valorTotal(valorTotal.setScale(2, ROUNDING_MODE))
                .detalhamento(detalhamento)
                .build();
    }

    private CalculoResultadoResponseDTO realizarCalculo(CalculoRequestDTO request) {
        CategoriaEnum categoriaEnum = CategoriaEnum.valueOf(request.getCategoria().toUpperCase());
        TabelaTarifaria tabela = encontrarTabelaVigente(categoriaEnum);
        return realizarCalculoComTabela(request, tabela);
    }

    private TabelaTarifaria encontrarTabelaVigente(com.projetoras.gestordetarifas.domain.enums.CategoriaEnum categoria) {
        LocalDate hoje = LocalDate.now();

        Optional<TabelaTarifaria> tabela = tabelaTarifariaRepository.findTabelaVigentePorCategoria(hoje, categoria);

        if (tabela.isEmpty()) {
            String mensagemErro = "No momento não há tabelas tarifárias vigentes, previsão: ";
            
            List<TabelaTarifaria> tabelasFuturas = tabelaTarifariaRepository.findTabelasFuturasPorCategoria(hoje, categoria);
            
            if (!tabelasFuturas.isEmpty()) {
                LocalDate proximaVigencia = tabelasFuturas.get(0).getVigenciaInicio();
                mensagemErro += proximaVigencia;
            } else {
                mensagemErro += "Sem previsão";
            }
            
            throw new RegraNegocioException(mensagemErro);
        }

        return tabela.get();
    }

    @Override
    public PaginacaoResultado<CalculoPersistidoResponseDTO> listarCalculos(Integer offset, Integer limit) {
        Pageable pageable = PaginacaoHelper.criarPageable(offset, limit);
        Page<Calculo> page = calculoRepository.findAllOrderByDataHoraCalculoDesc(pageable);

        return PaginacaoHelper.criarPaginacaoResultado(page, offset, limit, calculoMapper::toPersistedResponseDTO);
    }

    @Override
    @Transactional
    public List<CalculoResultadoResponseDTO> calcularEmLote(String categoria, CalculoLoteRequestDTO request) {
        try {
            CategoriaEnum categoriaEnum = CategoriaEnum.valueOf(categoria.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new ValidacaoException("Valor '" + categoria + "' inválido para o campo categoria. Valores aceitos: " + 
                Arrays.toString(CategoriaEnum.values()));
        }

        if (request.getCalculos() == null || request.getCalculos().isEmpty()) {
            throw new ValidacaoException("É obrigatório informar ao menos um cálculo");
        }

        List<CalculoResultadoResponseDTO> resultados = request.getCalculos()
                .stream()
                .map(item -> {
                    CalculoRequestDTO individualRequest = new CalculoRequestDTO();
                    individualRequest.setCategoria(categoria);
                    individualRequest.setConsumo(item.getConsumo());
                    return calcular(individualRequest);
                })
                .collect(Collectors.toList());

        return resultados;
    }

    @Override
    public List<CalculoPersistidoResponseDTO> listarTodosCalculos() {
        return calculoRepository.findAll()
                .stream()
                .map(calculoMapper::toPersistedResponseDTO)
                .toList();
    }

    @Override
    public PaginacaoResultado<CalculoPersistidoResponseDTO> listarCalculosPorCategoria(Integer offset, Integer limit, String categoria) {
        CategoriaEnum categoriaEnum = CategoriaEnum.valueOf(categoria.toUpperCase());
        Pageable pageable = PaginacaoHelper.criarPageable(offset, limit);
        Page<Calculo> page = calculoRepository.findByCategoria(categoriaEnum.name(), pageable);

        return PaginacaoHelper.criarPaginacaoResultado(page, offset, limit, calculoMapper::toPersistedResponseDTO);
    }

    @Override
    public List<CalculoPersistidoResponseDTO> listarTodosCalculosPorCategoria(String categoria) {
        CategoriaEnum categoriaEnum = CategoriaEnum.valueOf(categoria.toUpperCase());
        return calculoRepository.findAllByCategoriaOrderByDataHoraCalculoDesc(categoriaEnum.name())
                .stream()
                .map(calculoMapper::toPersistedResponseDTO)
                .toList();
    }

    @Override
    public CalculoPersistidoResponseDTO buscarPorUuid(UUID uuid) {
        Calculo entity = calculoRepository.findByUuid(uuid)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Cálculo não encontrado"));
        return calculoMapper.toPersistedResponseDTO(entity);
    }
}
