package com.projetoras.gestordetarifas.application.tabelatarifaria.service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.projetoras.gestordetarifas.application.common.response.PaginacaoResultado;
import com.projetoras.gestordetarifas.application.tabelatarifaria.dto.request.AtualizarTabelaTarifariaRequestDTO;
import com.projetoras.gestordetarifas.application.tabelatarifaria.dto.request.CadastroLoteRequestDTO;
import com.projetoras.gestordetarifas.application.tabelatarifaria.dto.request.CategoriaTarifaRequestDTO;
import com.projetoras.gestordetarifas.application.tabelatarifaria.dto.request.CriarTabelaTarifariaRequestDTO;
import com.projetoras.gestordetarifas.application.tabelatarifaria.dto.request.FaixaConsumoRequestDTO;
import com.projetoras.gestordetarifas.application.tabelatarifaria.dto.request.PatchTabelaTarifariaRequestDTO;
import com.projetoras.gestordetarifas.application.tabelatarifaria.dto.response.TabelaTarifariaResponseDTO;
import com.projetoras.gestordetarifas.application.tabelatarifaria.dto.response.TabelaTarifariaResumidaResponseDTO;
import com.projetoras.gestordetarifas.application.tabelatarifaria.entity.CategoriaTarifa;
import com.projetoras.gestordetarifas.application.tabelatarifaria.entity.FaixaConsumo;
import com.projetoras.gestordetarifas.application.tabelatarifaria.entity.TabelaTarifaria;
import com.projetoras.gestordetarifas.application.tabelatarifaria.mapper.TabelaTarifariaMapper;
import com.projetoras.gestordetarifas.application.tabelatarifaria.repository.TabelaTarifariaRepository;
import com.projetoras.gestordetarifas.application.tabelatarifaria.validator.TabelaTarifariaValidator;
import com.projetoras.gestordetarifas.domain.enums.CategoriaEnum;
import com.projetoras.gestordetarifas.infrastructure.exception.RecursoNaoEncontradoException;
import com.projetoras.gestordetarifas.infrastructure.exception.ValidacaoException;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class TabelaTarifariaServiceImpl implements TabelaTarifariaService {

    private final TabelaTarifariaRepository tabelaTarifariaRepository;
    private final TabelaTarifariaMapper tabelaTarifariaMapper;
    private final TabelaTarifariaValidator tabelaTarifariaValidator;
    private final TabelaTarifariaConsultaService consultaService;

    private void validarTabelaCompleta(TabelaTarifaria entity) {
        if (entity == null) {
            return;
        }
        if (entity.getCategorias() == null || entity.getCategorias().isEmpty()) {
            throw new ValidacaoException("Inconsistência de dados: tabela tarifária deve possuir categorias");
        }
        for (CategoriaEnum cat : CategoriaEnum.values()) {
            long count = entity.getCategorias().stream().filter(c -> cat.equals(c.getCategoria())).count();
            if (count == 0) {
                throw new ValidacaoException("Inconsistência de dados: categoria obrigatória ausente: " + cat);
            }
            if (count > 1) {
                throw new ValidacaoException("Inconsistência de dados: categoria duplicada: " + cat);
            }
        }
        
        for (CategoriaTarifa categoria : entity.getCategorias()) {
            if (categoria.getFaixas() == null || categoria.getFaixas().isEmpty()) {
                throw new ValidacaoException("Categoria " + categoria.getCategoria() + " deve possuir faixas de consumo");
            }
            
            validarIntegridadeFaixas(categoria.getFaixas(), categoria.getCategoria());
        }
    }
    
    private void validarTabelaAposPatch(TabelaTarifaria entity) {
        if (entity == null) {
            return;
        }
        if (entity.getCategorias() == null || entity.getCategorias().isEmpty()) {
            throw new ValidacaoException("Inconsistência de dados: tabela tarifária deve possuir categorias");
        }
        
        for (CategoriaTarifa categoria : entity.getCategorias()) {
            if (categoria.getFaixas() == null || categoria.getFaixas().isEmpty()) {
                throw new ValidacaoException("Categoria " + categoria.getCategoria() + " deve possuir faixas de consumo");
            }
            
            List<FaixaConsumo> faixasVisiveis = categoria.getFaixas().stream()
                    .filter(f -> Boolean.TRUE.equals(f.getVisivel()))
                    .toList();
            
            if (!faixasVisiveis.isEmpty()) {
                validarIntegridadeFaixas(faixasVisiveis, categoria.getCategoria());
            }
        }
    }
    
    private void validarIntegridadeFaixas(List<FaixaConsumo> faixas, CategoriaEnum categoria) {
        List<String> erros = new ArrayList<>();
        
        List<FaixaConsumo> ordenadas = faixas.stream()
                .filter(f -> Boolean.TRUE.equals(f.getVisivel()))
                .sorted(Comparator.comparing(FaixaConsumo::getInicio))
                .toList();

        if (ordenadas.isEmpty()) {
            throw new ValidacaoException("Categoria " + categoria + " deve possuir faixas visíveis");
        }

        if (!ordenadas.get(0).getInicio().equals(0)) {
            erros.add("A primeira faixa deve iniciar em 0");
        }

        for (int i = 1; i < ordenadas.size(); i++) {
            FaixaConsumo atual = ordenadas.get(i);
            FaixaConsumo anterior = ordenadas.get(i - 1);

            if (anterior.getFim() == null) {
                erros.add("Não pode existir faixa após uma faixa com fim aberto");
            } else if (!atual.getInicio().equals(anterior.getFim() + 1)) {
                erros.add(String.format("Lacuna entre faixas: faixa %d-%d e faixa %d-%d", 
                    anterior.getInicio(), anterior.getFim(),
                    atual.getInicio(), atual.getFim()));
            }

            if (anterior.getFim() != null && atual.getInicio() <= anterior.getFim()) {
                erros.add(String.format("Sobreposição de faixas: faixa %d-%d sobrepõe faixa %d-%d",
                    atual.getInicio(), atual.getFim(),
                    anterior.getInicio(), anterior.getFim()));
            }
        }

        FaixaConsumo ultima = ordenadas.get(ordenadas.size() - 1);
        if (ultima.getFim() != null) {
            erros.add("A última faixa deve ter fim aberto (null)");
        }

        for (FaixaConsumo faixa : ordenadas) {
            if (faixa.getFim() != null && faixa.getFim() <= faixa.getInicio()) {
                erros.add(String.format("Faixa %d-%d: fim deve ser maior que início",
                    faixa.getInicio(), faixa.getFim()));
            }

            if (faixa.getInicio() < 0) {
                erros.add(String.format("Faixa %d-%d: início não pode ser negativo",
                    faixa.getInicio(), faixa.getFim()));
            }
        }

        if (!erros.isEmpty()) {
            throw new ValidacaoException("Erros nas faixas da categoria " + categoria + ": " + String.join(", ", erros));
        }
    }

    private void validarSobreposicaoVigenciaTabela(LocalDate vigenciaInicio, LocalDate vigenciaFim, UUID uuidTabela) {
        if (vigenciaInicio == null) {
            throw new ValidacaoException("Data de início da vigência é obrigatória");
        }
        
        if (vigenciaFim != null && !vigenciaFim.isAfter(vigenciaInicio)) {
            throw new ValidacaoException("Data de fim da vigência deve ser posterior à data de início");
        }
        
        boolean existeSobreposicao = tabelaTarifariaRepository.existsSobreposicaoVigenciaTabela(
                vigenciaInicio,
                vigenciaFim,
                uuidTabela);
        if (existeSobreposicao) {
            throw new ValidacaoException("A vigência informada gera sobreposição com outra tabela tarifária");
        }
    }

    @Override
    @Transactional
    public TabelaTarifariaResponseDTO criar(CriarTabelaTarifariaRequestDTO request) {
        tabelaTarifariaValidator.validarCriacao(request);

        TabelaTarifaria entity = tabelaTarifariaMapper.toEntity(request);

        if (entity.getCategorias() != null) {
            for (CategoriaTarifa categoria : entity.getCategorias()) {
                categoria.setTabelaTarifaria(entity);
                if (categoria.getFaixas() != null) {
                    for (FaixaConsumo faixa : categoria.getFaixas()) {
                        faixa.setCategoriaTarifa(categoria);
                            faixa.setVisivel(true);
                    }
                }
            }
        }

        validarTabelaCompleta(entity);

        validarSobreposicaoVigenciaTabela(entity.getVigenciaInicio(), entity.getVigenciaFim(), null);

        TabelaTarifaria saved = tabelaTarifariaRepository.save(entity);
        return tabelaTarifariaMapper.toResponseDTO(saved);
    }

    @Override
    public TabelaTarifariaResponseDTO buscarPorUuid(UUID uuid) {
        TabelaTarifaria entity = tabelaTarifariaRepository.findByUuidAndVisivelTrue(uuid)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Tabela tarifária não encontrada"));
        return tabelaTarifariaMapper.toResponseDTO(entity);
    }

    @Override
    public TabelaTarifariaResponseDTO atualizarCompleto(UUID uuid, AtualizarTabelaTarifariaRequestDTO request) {
        TabelaTarifaria entity = tabelaTarifariaRepository.findByUuidAndVisivelTrue(uuid)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Tabela tarifária não encontrada"));

        validarTabelaCompleta(entity);

        tabelaTarifariaValidator.validarImutabilidade(entity);

        tabelaTarifariaValidator.validarAtualizacaoCompleto(request);

        entity.setNome(request.getNome());
        entity.setVigenciaInicio(request.getVigenciaInicio());
        entity.setVigenciaFim(request.getVigenciaFim());

        if (request.getCategorias() != null) {
            if (entity.getCategorias() == null) {
                entity.setCategorias(new ArrayList<>());
            }

            java.util.Map<CategoriaEnum, CategoriaTarifa> categoriasExistentes = new java.util.HashMap<>();
            if (entity.getCategorias() != null) {
                for (CategoriaTarifa cat : entity.getCategorias()) {
                    categoriasExistentes.put(cat.getCategoria(), cat);
                }
            }

            List<CategoriaTarifa> categoriasAtualizadas = new ArrayList<>();

            for (CategoriaTarifaRequestDTO categoriaDto : request.getCategorias()) {
                CategoriaTarifa categoria;

                if (categoriasExistentes.containsKey(categoriaDto.getCategoria())) {
                    categoria = categoriasExistentes.get(categoriaDto.getCategoria());

                    if (categoria.getFaixas() != null) {
                        categoria.getFaixas().clear();
                    } else {
                        categoria.setFaixas(new ArrayList<>());
                    }

                    if (categoriaDto.getFaixas() != null) {
                        for (FaixaConsumoRequestDTO faixaDto : categoriaDto.getFaixas()) {
                            FaixaConsumo faixa = new FaixaConsumo();
                            faixa.setInicio(faixaDto.getInicio());
                            faixa.setFim(faixaDto.getFim());
                            faixa.setValorUnitario(faixaDto.getValorUnitario());
                            faixa.setCategoriaTarifa(categoria);
                            faixa.setVisivel(true);
                            categoria.getFaixas().add(faixa);
                        }
                    }
                } else {
                    categoria = new CategoriaTarifa();
                    categoria.setCategoria(categoriaDto.getCategoria());
                    categoria.setTabelaTarifaria(entity);

                    if (categoriaDto.getFaixas() != null) {
                        List<FaixaConsumo> faixas = new ArrayList<>();
                        for (FaixaConsumoRequestDTO faixaDto : categoriaDto.getFaixas()) {
                            FaixaConsumo faixa = new FaixaConsumo();
                            faixa.setInicio(faixaDto.getInicio());
                            faixa.setFim(faixaDto.getFim());
                            faixa.setValorUnitario(faixaDto.getValorUnitario());
                            faixa.setCategoriaTarifa(categoria);
                            faixa.setVisivel(true);
                            faixas.add(faixa);
                        }
                        categoria.setFaixas(faixas);
                    }
                }

                categoriasAtualizadas.add(categoria);
            }

            entity.getCategorias().clear();
            entity.getCategorias().addAll(categoriasAtualizadas);
        }

        validarSobreposicaoVigenciaTabela(entity.getVigenciaInicio(), entity.getVigenciaFim(), uuid);
        validarTabelaCompleta(entity);

        TabelaTarifaria updated = tabelaTarifariaRepository.save(entity);
        return tabelaTarifariaMapper.toResponseDTO(updated);
    }

    @Override
    public TabelaTarifariaResponseDTO atualizarParcial(UUID uuid, PatchTabelaTarifariaRequestDTO request) {
        TabelaTarifaria entity = tabelaTarifariaRepository.findByUuidAndVisivelTrue(uuid)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Tabela tarifária não encontrada"));

        validarTabelaCompleta(entity);

        tabelaTarifariaValidator.validarAtualizacaoParcial(request, entity);

        tabelaTarifariaMapper.patchEntity(entity, request);

        if (request.getCategorias() != null && !request.getCategorias().isEmpty()) {
            java.util.Map<CategoriaEnum, CategoriaTarifa> categoriasExistentes = new java.util.HashMap<>();
            if (entity.getCategorias() != null) {
                for (CategoriaTarifa cat : entity.getCategorias()) {
                    categoriasExistentes.put(cat.getCategoria(), cat);
                }
            }

            for (CategoriaTarifaRequestDTO categoriaDto : request.getCategorias()) {
                CategoriaTarifa categoria = categoriasExistentes.get(categoriaDto.getCategoria());
                
                if (categoria != null) {
                    if (categoriaDto.getFaixas() != null && !categoriaDto.getFaixas().isEmpty()) {
                        if (categoria.getFaixas() != null) {
                            List<FaixaConsumo> faixasExistentes = new ArrayList<>(categoria.getFaixas());
                            
                            while (faixasExistentes.size() > categoriaDto.getFaixas().size()) {
                                FaixaConsumo faixaRemover = faixasExistentes.remove(faixasExistentes.size() - 1);
                                faixaRemover.setVisivel(false);
                                faixaRemover.setDeletadoEm(java.time.Instant.now());
                            }
                            
                            for (FaixaConsumoRequestDTO faixaDto : categoriaDto.getFaixas()) {
                                FaixaConsumo faixaExistente = null;
                                
                                for (FaixaConsumo faixa : faixasExistentes) {
                                    if (faixa.getInicio().equals(faixaDto.getInicio())) {
                                        faixaExistente = faixa;
                                        break;
                                    }
                                }
                                
                                if (faixaExistente != null) {
                                    faixaExistente.setInicio(faixaDto.getInicio());
                                    faixaExistente.setFim(faixaDto.getFim());
                                    faixaExistente.setValorUnitario(faixaDto.getValorUnitario());
                                    faixaExistente.setVisivel(true);
                                } else {
                                    FaixaConsumo faixaNova = new FaixaConsumo();
                                    faixaNova.setInicio(faixaDto.getInicio());
                                    faixaNova.setFim(faixaDto.getFim());
                                    faixaNova.setValorUnitario(faixaDto.getValorUnitario());
                                    faixaNova.setCategoriaTarifa(categoria);
                                    faixaNova.setVisivel(true);
                                    categoria.getFaixas().add(faixaNova);
                                }
                            }
                        } else {
                            categoria.setFaixas(new ArrayList<>());
                            for (FaixaConsumoRequestDTO faixaDto : categoriaDto.getFaixas()) {
                                FaixaConsumo faixa = new FaixaConsumo();
                                faixa.setInicio(faixaDto.getInicio());
                                faixa.setFim(faixaDto.getFim());
                                faixa.setValorUnitario(faixaDto.getValorUnitario());
                                faixa.setCategoriaTarifa(categoria);
                                faixa.setVisivel(true);
                                categoria.getFaixas().add(faixa);
                            }
                        }
                    }
                }
            }
        }

        boolean isTabelaVigente = tabelaTarifariaValidator.possuiVigenciaIniciada(entity);
        boolean isApenasVigenciaFim = request.getVigenciaFim() != null && 
                                     request.getVigenciaInicio() == null && 
                                     (request.getCategorias() == null || request.getCategorias().isEmpty()) &&
                                     request.getNome() == null;
        
        if (!isTabelaVigente || !isApenasVigenciaFim) {
            validarSobreposicaoVigenciaTabela(entity.getVigenciaInicio(), entity.getVigenciaFim(), uuid);
        }
        
        if (!isTabelaVigente || !isApenasVigenciaFim) {
            validarTabelaAposPatch(entity);
        }

        if (entity.getCategorias() != null) {
            for (CategoriaTarifa categoria : entity.getCategorias()) {
                categoria.setTabelaTarifaria(entity);
                if (categoria.getFaixas() != null) {
                    for (FaixaConsumo faixa : categoria.getFaixas()) {
                        faixa.setCategoriaTarifa(categoria);
                            faixa.setVisivel(true);
                    }
                }
            }
        }

        TabelaTarifaria updated = tabelaTarifariaRepository.save(entity);
        return tabelaTarifariaMapper.toResponseDTO(updated);
    }

    @Override
    @Transactional
    public void deletar(UUID uuid) {
        TabelaTarifaria entity = tabelaTarifariaRepository.findByUuidAndVisivelTrue(uuid)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Tabela tarifária não encontrada"));

        entity.setVisivel(false);
        entity.setDeletadoEm(java.time.Instant.now());
        entity.setAtualizadoEm(java.time.Instant.now());

        if (entity.getCategorias() != null) {
            for (CategoriaTarifa categoria : entity.getCategorias()) {
                if (categoria.getFaixas() != null) {
                    for (FaixaConsumo faixa : categoria.getFaixas()) {
                        faixa.setVisivel(false);
                        faixa.setDeletadoEm(java.time.Instant.now());
                        faixa.setAtualizadoEm(java.time.Instant.now());
                    }
                }
            }
        }

        tabelaTarifariaRepository.save(entity);
    }

    @Override
    @Transactional
    public List<TabelaTarifariaResponseDTO> criarEmLote(CadastroLoteRequestDTO request) {
        // Validar sobreposição entre tabelas do mesmo lote antes de processar
        validarSobreposicaoEntreTabelasDoLote(request.getTabelas());
        
        List<TabelaTarifariaResponseDTO> resultados = new ArrayList<>();

        for (CadastroLoteRequestDTO.TabelaLoteDTO tabelaDTO : request.getTabelas()) {
            CriarTabelaTarifariaRequestDTO criarRequest = new CriarTabelaTarifariaRequestDTO();
            criarRequest.setNome(tabelaDTO.getNome());
            criarRequest.setVigenciaInicio(tabelaDTO.getVigenciaInicio());
            criarRequest.setVigenciaFim(tabelaDTO.getVigenciaFim());
            criarRequest.setCategorias(tabelaDTO.getCategorias());

            TabelaTarifariaResponseDTO response = criar(criarRequest);
            resultados.add(response);
        }

        return resultados;
    }

    @Override
    public PaginacaoResultado<TabelaTarifariaResponseDTO> listar(Integer offset, Integer limit, String categoria) {
        return consultaService.listar(offset, limit, categoria);
    }

    @Override
    public List<TabelaTarifariaResponseDTO> listar(String categoria) {
        return consultaService.listar(categoria);
    }

    @Override
    public List<TabelaTarifariaResponseDTO> listarTodos(String categoria) {
        return consultaService.listarTodos(categoria);
    }

    @Override
    public List<TabelaTarifariaResponseDTO> listarVigente(String categoria) {
        return consultaService.listarVigente(categoria);
    }

    @Override
    public PaginacaoResultado<TabelaTarifariaResponseDTO> listarVigente(Integer offset, Integer limit, String categoria) {
        return consultaService.listarVigente(offset, limit, categoria);
    }

    @Override
    public List<TabelaTarifariaResponseDTO> listarPassadas(String categoria) {
        return consultaService.listarPassadas(categoria);
    }

    @Override
    public PaginacaoResultado<TabelaTarifariaResponseDTO> listarPassadas(Integer offset, Integer limit, String categoria) {
        return consultaService.listarPassadas(offset, limit, categoria);
    }

    @Override
    public List<TabelaTarifariaResponseDTO> listarFuturas(String categoria) {
        return consultaService.listarFuturas(categoria);
    }

    @Override
    public PaginacaoResultado<TabelaTarifariaResponseDTO> listarFuturas(Integer offset, Integer limit, String categoria) {
        return consultaService.listarFuturas(offset, limit, categoria);
    }

    @Override
    public List<TabelaTarifariaResumidaResponseDTO> listarResumidoPorCategoria(String categoria) {
        return consultaService.listarResumidoPorCategoria(categoria);
    }

    @Override
    public PaginacaoResultado<TabelaTarifariaResumidaResponseDTO> listarResumidoPorCategoria(Integer offset, Integer limit, String categoria) {
        return consultaService.listarResumidoPorCategoria(offset, limit, categoria);
    }

    @Override
    public List<TabelaTarifariaResumidaResponseDTO> listarVigenteResumidoPorCategoria(String categoria) {
        return consultaService.listarVigenteResumidoPorCategoria(categoria);
    }

    @Override
    public PaginacaoResultado<TabelaTarifariaResumidaResponseDTO> listarVigenteResumidoPorCategoria(Integer offset, Integer limit, String categoria) {
        return consultaService.listarVigenteResumidoPorCategoria(offset, limit, categoria);
    }

    @Override
    public List<TabelaTarifariaResumidaResponseDTO> listarPassadasResumidoPorCategoria(String categoria) {
        return consultaService.listarPassadasResumidoPorCategoria(categoria);
    }

    @Override
    public PaginacaoResultado<TabelaTarifariaResumidaResponseDTO> listarPassadasResumidoPorCategoria(Integer offset, Integer limit, String categoria) {
        return consultaService.listarPassadasResumidoPorCategoria(offset, limit, categoria);
    }

    @Override
    public List<TabelaTarifariaResumidaResponseDTO> listarFuturasResumidoPorCategoria(String categoria) {
        return consultaService.listarFuturasResumidoPorCategoria(categoria);
    }

    @Override
    public PaginacaoResultado<TabelaTarifariaResumidaResponseDTO> listarFuturasResumidoPorCategoria(Integer offset, Integer limit, String categoria) {
        return consultaService.listarFuturasResumidoPorCategoria(offset, limit, categoria);
    }

    private void validarSobreposicaoEntreTabelasDoLote(List<CadastroLoteRequestDTO.TabelaLoteDTO> tabelas) {
        List<String> erros = new ArrayList<>();
        
        for (int i = 0; i < tabelas.size(); i++) {
            CadastroLoteRequestDTO.TabelaLoteDTO tabelaAtual = tabelas.get(i);
            
            if (tabelaAtual.getVigenciaInicio() == null) {
                erros.add("Tabela " + (i + 1) + ": vigência inicial é obrigatória");
                continue;
            }
            
            if (tabelaAtual.getVigenciaFim() != null && 
                tabelaAtual.getVigenciaFim().isBefore(tabelaAtual.getVigenciaInicio())) {
                erros.add("Tabela " + (i + 1) + ": vigência final não pode ser anterior à vigência inicial");
                continue;
            }
            
            for (int j = 0; j < tabelas.size(); j++) {
                if (i == j) continue;
                
                CadastroLoteRequestDTO.TabelaLoteDTO outraTabela = tabelas.get(j);
                
                if (existeSobreposicaoVigencia(
                    tabelaAtual.getVigenciaInicio(),
                    tabelaAtual.getVigenciaFim(),
                    outraTabela.getVigenciaInicio(),
                    outraTabela.getVigenciaFim())) {
                    erros.add("Tabela " + (i + 1) + " (" + tabelaAtual.getNome() + 
                              ") tem sobreposição de vigência com Tabela " + (j + 1) + 
                              " (" + outraTabela.getNome() + ")");
                }
            }
        }
        
        if (!erros.isEmpty()) {
            throw new ValidacaoException("Erros de validação no lote: " + String.join(", ", erros));
        }
    }
    
    private boolean existeSobreposicaoVigencia(
            LocalDate inicio1, LocalDate fim1,
            LocalDate inicio2, LocalDate fim2) {
        
        if (inicio1 == null || inicio2 == null) {
            return false;
        }
        
        LocalDate fim1Efetivo = fim1 != null ? fim1 : LocalDate.MAX;
        LocalDate fim2Efetivo = fim2 != null ? fim2 : LocalDate.MAX;
        
        return !(fim1Efetivo.isBefore(inicio2) || fim2Efetivo.isBefore(inicio1));
    }

}
