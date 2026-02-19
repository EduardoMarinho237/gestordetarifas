package com.projetoras.gestordetarifas.application.tabelatarifaria.validator;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Component;

import com.projetoras.gestordetarifas.application.tabelatarifaria.dto.request.AtualizarTabelaTarifariaRequestDTO;
import com.projetoras.gestordetarifas.application.tabelatarifaria.dto.request.CategoriaTarifaRequestDTO;
import com.projetoras.gestordetarifas.application.tabelatarifaria.dto.request.CriarTabelaTarifariaRequestDTO;
import com.projetoras.gestordetarifas.application.tabelatarifaria.dto.request.PatchTabelaTarifariaRequestDTO;
import com.projetoras.gestordetarifas.application.tabelatarifaria.entity.TabelaTarifaria;
import com.projetoras.gestordetarifas.application.tabelatarifaria.repository.TabelaTarifariaRepository;
import com.projetoras.gestordetarifas.domain.enums.CategoriaEnum;
import com.projetoras.gestordetarifas.infrastructure.exception.ValidacaoException;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class TabelaTarifariaValidator {

    private final FaixaConsumoValidator faixaConsumoValidator;
    private final TabelaTarifariaRepository tabelaTarifariaRepository;

    public void validarCriacao(CriarTabelaTarifariaRequestDTO request) {
        List<String> erros = new ArrayList<>();

        if (request.getVigenciaInicio() == null) {
            erros.add("É obrigatório informar a vigência inicial da tabela");
        }

        if (request.getVigenciaFim() != null && request.getVigenciaInicio() != null
                && request.getVigenciaFim().isBefore(request.getVigenciaInicio())) {
            erros.add("Vigência final não pode ser anterior à vigência inicial");
        }

        if (request.getCategorias() == null || request.getCategorias().isEmpty()) {
            erros.add("É obrigatório informar ao menos uma categoria");
        } else {
            List<CategoriaEnum> categoriasObrigatorias = Arrays.asList(CategoriaEnum.values());
            if (request.getCategorias().size() != categoriasObrigatorias.size()) {
                erros.add("A tabela tarifária deve conter todas as categorias: " + categoriasObrigatorias);
            }

            for (CategoriaEnum catObrigatoria : categoriasObrigatorias) {
                long count = request.getCategorias().stream().filter(c -> catObrigatoria.equals(c.getCategoria())).count();
                if (count == 0) {
                    erros.add("Categoria obrigatória ausente: " + catObrigatoria);
                } else if (count > 1) {
                    erros.add("Categoria duplicada: " + catObrigatoria);
                }
            }
        }

        if (request.getVigenciaInicio() != null) {
            boolean existeSobreposicao = tabelaTarifariaRepository.existsSobreposicaoVigenciaTabela(
                    request.getVigenciaInicio(),
                    request.getVigenciaFim(),
                    null);
            if (existeSobreposicao) {
                erros.add("A vigência informada gera sobreposição com outra tabela tarifária");
            }
        }

        if (request.getCategorias() != null) {
            for (var categoria : request.getCategorias()) {
                try {
                    faixaConsumoValidator.validar(categoria.getFaixas());
                } catch (ValidacaoException e) {
                    erros.add("Categoria " + categoria.getCategoria() + ": " + e.getMessage());
                }
            }
        }

        if (!erros.isEmpty()) {
            throw new ValidacaoException(String.join(", ", erros));
        }
    }

    public void validarAtualizacaoCompleto(AtualizarTabelaTarifariaRequestDTO request) {
        List<String> erros = new ArrayList<>();

        if (request.getVigenciaInicio() == null) {
            erros.add("É obrigatório informar a vigência inicial da tabela");
        }
        if (request.getVigenciaFim() != null && request.getVigenciaInicio() != null
                && request.getVigenciaFim().isBefore(request.getVigenciaInicio())) {
            erros.add("Vigência final não pode ser anterior à vigência inicial");
        }

        if (request.getCategorias() == null || request.getCategorias().isEmpty()) {
            erros.add("É obrigatório informar ao menos uma categoria");
        } else {
            List<CategoriaEnum> categoriasObrigatorias = Arrays.asList(CategoriaEnum.values());
            if (request.getCategorias().size() != categoriasObrigatorias.size()) {
                erros.add("A tabela tarifária deve conter todas as categorias: " + categoriasObrigatorias);
            }
            for (CategoriaEnum catObrigatoria : categoriasObrigatorias) {
                long count = request.getCategorias().stream().filter(c -> catObrigatoria.equals(c.getCategoria())).count();
                if (count == 0) {
                    erros.add("Categoria obrigatória ausente: " + catObrigatoria);
                } else if (count > 1) {
                    erros.add("Categoria duplicada: " + catObrigatoria);
                }
            }
        }

        if (request.getCategorias() != null) {
            for (var categoria : request.getCategorias()) {
                try {
                    faixaConsumoValidator.validar(categoria.getFaixas());
                } catch (ValidacaoException e) {
                    erros.add("Categoria " + categoria.getCategoria() + ": " + e.getMessage());
                }
            }
        }

        if (!erros.isEmpty()) {
            throw new ValidacaoException(String.join(", ", erros));
        }
    }

    public void validarAtualizacaoParcial(PatchTabelaTarifariaRequestDTO request, TabelaTarifaria entity) {
        List<String> erros = new ArrayList<>();

        if (isTabelaPassada(entity)) {
            erros.add("Tabela passada não pode ser alterada para manter consistência de cálculos históricos");
        }

        if (possuiVigenciaIniciada(entity)) {
            if (request.getNome() != null || 
                (request.getVigenciaInicio() != null && !request.getVigenciaInicio().equals(entity.getVigenciaInicio())) ||
                (request.getCategorias() != null && !request.getCategorias().isEmpty())) {
                erros.add("Tabela com vigência iniciada só permite alterar vigenciaFim");
            }
            
            if (request.getVigenciaFim() != null) {
                validarAlteracaoVigenciaFimTabelaVigente(request.getVigenciaFim(), entity);
            }
        } else {
            
            if (request.getNome() != null && (request.getNome().trim().isEmpty() || request.getNome().length() < 3)) {
                erros.add("Nome da tabela deve ter pelo menos 3 caracteres");
            }
            
            if (request.getVigenciaInicio() != null && request.getVigenciaFim() != null
                    && request.getVigenciaFim().isBefore(request.getVigenciaInicio())) {
                erros.add("Vigência final não pode ser anterior à vigência inicial");
            }
            
            if ((request.getVigenciaInicio() != null || request.getVigenciaFim() != null)) {
                LocalDate novaInicio = request.getVigenciaInicio() != null ? request.getVigenciaInicio() : entity.getVigenciaInicio();
                LocalDate novaFim = request.getVigenciaFim() != null ? request.getVigenciaFim() : entity.getVigenciaFim();
                
                boolean existeSobreposicao = tabelaTarifariaRepository.existsSobreposicaoVigenciaTabela(
                        novaInicio,
                        novaFim,
                        entity.getUuid());
                if (existeSobreposicao) {
                    erros.add("A vigência informada gera sobreposição com outra tabela tarifária");
                }
            }
            
            if (request.getCategorias() != null && !request.getCategorias().isEmpty()) {
                if (request.getCategorias().size() > 1) {
                    erros.add("PATCH só permite alterar uma categoria por request. Para múltiplas categorias, use PUT.");
                } else {
                    validarCategoriasPatch(request.getCategorias(), entity, erros);
                }
            }
        }

        if (!erros.isEmpty()) {
            throw new ValidacaoException(String.join(", ", erros));
        }
    }

    public void validarImutabilidade(TabelaTarifaria entity) {
        if (isTabelaPassada(entity)) {
            throw new ValidacaoException("Tabela passada não pode ser alterada para manter consistência de cálculos históricos");
        }
        
        if (possuiVigenciaIniciada(entity)) {
            throw new ValidacaoException("Tabela com vigência iniciada não pode ser alterada via PUT. Use PATCH para alterar apenas vigenciaFim.");
        }
    }

    public void validarTabelaVigentePorCategoria(CategoriaEnum categoria) {
        Optional<TabelaTarifaria> tabelaVigente = tabelaTarifariaRepository
                .findTabelaVigentePorCategoria(LocalDate.now(), categoria);
        if (tabelaVigente.isPresent()) {
            throw new ValidacaoException("Já existe uma tabela vigente para a categoria " + 
                categoria + ". A tabela existente será encerrada automaticamente.");
        }
    }

    public Optional<TabelaTarifaria> encontrarTabelaVigentePorCategoria(CategoriaEnum categoria) {
        return tabelaTarifariaRepository.findTabelaVigentePorCategoria(LocalDate.now(), categoria);
    }

    private void validarCategoriasPatch(List<CategoriaTarifaRequestDTO> categoriasRequest, TabelaTarifaria entity, List<String> erros) {
        for (CategoriaTarifaRequestDTO catRequest : categoriasRequest) {
            if (catRequest.getCategoria() == null) {
                erros.add("Categoria não pode ser nula");
                continue;
            }
            
            boolean categoriaExisteNaTabela = entity.getCategorias().stream()
                .anyMatch(catEntity -> catEntity.getCategoria().equals(catRequest.getCategoria()));
            
            if (!categoriaExisteNaTabela) {
                erros.add("Categoria " + catRequest.getCategoria() + " não existe nesta tabela. Não é permitido alterar nomes de categorias.");
                continue;
            }
            
            // if (catRequest.getFaixas() != null && !catRequest.getFaixas().isEmpty()) {
            //     try {
            //         faixaConsumoValidator.validar(catRequest.getFaixas());
            //     } catch (ValidacaoException e) {
            //         erros.add("Categoria " + catRequest.getCategoria() + ": " + e.getMessage() + 
            //             ". As faixas devem ser completas e consistentes (0 até infinito, sem sobreposição ou lacunas).");
            //     }
            // }
        }
        
        List<CategoriaEnum> categoriasNoRequest = categoriasRequest.stream()
            .map(CategoriaTarifaRequestDTO::getCategoria)
            .toList();
            
        long totalCategorias = categoriasNoRequest.size();
        long categoriasUnicas = categoriasNoRequest.stream().distinct().count();
        
        if (totalCategorias != categoriasUnicas) {
            erros.add("Não é permitido duplicar categorias no request. Cada categoria deve aparecer apenas uma vez.");
        }
    }
    
    private boolean isTabelaPassada(TabelaTarifaria entity) {
        LocalDate hoje = LocalDate.now();
        if (entity == null || entity.getVigenciaFim() == null) {
            return false;
        }
        return entity.getVigenciaFim().isBefore(hoje);
    }

    public boolean possuiVigenciaIniciada(TabelaTarifaria entity) {
        LocalDate hoje = LocalDate.now();
        if (entity == null) {
            return false;
        }
        LocalDate inicio = entity.getVigenciaInicio();
        LocalDate fim = entity.getVigenciaFim();
        if (inicio == null) {
            return false;
        }
        return !hoje.isBefore(inicio) && (fim == null || !fim.isBefore(hoje));
    }

    private void validarAlteracaoVigenciaFimTabelaVigente(LocalDate novaVigenciaFim, TabelaTarifaria entity) {
        LocalDate hoje = LocalDate.now();
        
        if (novaVigenciaFim.isBefore(hoje) || novaVigenciaFim.isEqual(hoje)) {
            throw new ValidacaoException("Vigência fim deve ser uma data futura (posterior à data atual)");
        }
        
        if (novaVigenciaFim.isBefore(entity.getVigenciaInicio())) {
            throw new ValidacaoException("Vigência fim não pode ser anterior à vigência início");
        }
        
        boolean existeSobreposicao = tabelaTarifariaRepository.existsSobreposicaoVigenciaTabela(
                entity.getVigenciaInicio(),
                novaVigenciaFim,
                entity.getUuid());
        if (existeSobreposicao) {
            throw new ValidacaoException("A nova vigência fim gera sobreposição com outra tabela tarifária");
        }
    }
}

