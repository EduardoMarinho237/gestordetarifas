package com.projetoras.gestordetarifas.application.tabelatarifaria.validator;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import org.springframework.stereotype.Component;

import com.projetoras.gestordetarifas.application.tabelatarifaria.dto.request.FaixaConsumoRequestDTO;
import com.projetoras.gestordetarifas.infrastructure.exception.ValidacaoException;

@Component
public class FaixaConsumoValidator {

    public void validar(List<FaixaConsumoRequestDTO> faixas) {
        List<String> erros = new ArrayList<>();

        if (faixas == null || faixas.isEmpty()) {
            erros.add("É obrigatório informar ao menos uma faixa");
        } else {
            validarEstruturaCompleta(faixas, erros);
        }

        if (!erros.isEmpty()) {
            throw new ValidacaoException(String.join(", ", erros));
        }
    }

    private void validarEstruturaCompleta(List<FaixaConsumoRequestDTO> faixas, List<String> erros) {
        for (int i = 0; i < faixas.size(); i++) {
            FaixaConsumoRequestDTO faixa = faixas.get(i);
            if (faixa.getInicio() == null) {
                erros.add("Faixa " + (i + 1) + ": início não pode ser nulo");
            }
            if (faixa.getValorUnitario() == null) {
                erros.add("Faixa " + (i + 1) + ": valor unitário não pode ser nulo");
            }
        }
        
        if (!erros.isEmpty()) {
            return;
        }
        
        List<FaixaConsumoRequestDTO> ordenadas = faixas.stream()
                .sorted(Comparator.comparing(FaixaConsumoRequestDTO::getInicio))
                .toList();

        validarCoberturaInicial(ordenadas, erros);
        validarContinuidade(ordenadas, erros);
        validarSobreposicao(ordenadas, erros);
        validarUltimaFaixa(ordenadas, erros);
        validarConsistenciaInterna(ordenadas, erros);
    }

    private void validarCoberturaInicial(List<FaixaConsumoRequestDTO> ordenadas, List<String> erros) {
        if (ordenadas.isEmpty() || !ordenadas.get(0).getInicio().equals(0)) {
            erros.add("A primeira faixa deve iniciar em 0 (Regra de cobertura completa)");
        }
    }

    private void validarContinuidade(List<FaixaConsumoRequestDTO> ordenadas, List<String> erros) {
        for (int i = 1; i < ordenadas.size(); i++) {
            FaixaConsumoRequestDTO atual = ordenadas.get(i);
            FaixaConsumoRequestDTO anterior = ordenadas.get(i - 1);

            if (anterior.getFim() == null) {
                erros.add("Não pode existir faixa após uma faixa com fim aberto (null)");
            } else if (!atual.getInicio().equals(anterior.getFim() + 1)) {
                erros.add(String.format("Lacuna entre faixas: faixa %d-%d e faixa %d-%d (deveria iniciar em %d)",
                        anterior.getInicio(), anterior.getFim(),
                        atual.getInicio(), atual.getFim(),
                        anterior.getFim() + 1));
            }
        }
    }

    private void validarSobreposicao(List<FaixaConsumoRequestDTO> ordenadas, List<String> erros) {
        for (int i = 1; i < ordenadas.size(); i++) {
            FaixaConsumoRequestDTO atual = ordenadas.get(i);
            FaixaConsumoRequestDTO anterior = ordenadas.get(i - 1);

            if (anterior.getFim() != null && atual.getInicio() <= anterior.getFim()) {
                erros.add(String.format("Sobreposição de faixas: faixa %d-%d sobrepõe faixa %d-%d",
                        atual.getInicio(), atual.getFim(),
                        anterior.getInicio(), anterior.getFim()));
            }
        }
    }

    private void validarUltimaFaixa(List<FaixaConsumoRequestDTO> ordenadas, List<String> erros) {
        FaixaConsumoRequestDTO ultima = ordenadas.get(ordenadas.size() - 1);
        if (ultima.getFim() != null) {
            erros.add("A última faixa deve ter fim = null (faixa aberta)");
        }
    }

    private void validarConsistenciaInterna(List<FaixaConsumoRequestDTO> ordenadas, List<String> erros) {
        for (int i = 0; i < ordenadas.size(); i++) {
            FaixaConsumoRequestDTO atual = ordenadas.get(i);

            if (atual.getFim() != null && atual.getFim() <= atual.getInicio()) {
                erros.add(String.format("Faixa %d-%d: fim deve ser maior que início",
                        atual.getInicio(), atual.getFim()));
            }

            if (atual.getInicio() < 0) {
                erros.add(String.format("Faixa %d-%d: início não pode ser negativo",
                        atual.getInicio(), atual.getFim()));
            }

            for (int j = i + 1; j < ordenadas.size(); j++) {
                FaixaConsumoRequestDTO outra = ordenadas.get(j);
                if (atual.getInicio().equals(outra.getInicio())) {
                    erros.add(String.format("Faixa duplicada: início %d aparece mais de uma vez",
                            atual.getInicio()));
                }
            }
        }
    }
}
