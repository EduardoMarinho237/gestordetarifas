package com.projetoras.gestordetarifas.application.home.controller;

import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HomeController {

    @GetMapping(value = "/", produces = MediaType.TEXT_PLAIN_VALUE)
    public String home() {
        return """
               ========================================
               API DE GESTAO DE TARIFAS
               ========================================

               ENDPOINTS PRINCIPAIS:

               1. TABELAS TARIFARIAS (/api/tabelas-tarifarias)
                  - POST /                           - Criar tabela
                  - POST /lote                       - Criar em lote
                  - GET  /                           - Listar todas (pagination opcional)
                  - GET  /vigente                    - Listar tabela vigente
                  - GET  /passadas                    - Listar tabelas passadas
                  - GET  /futuras                    - Listar tabelas futuras
                  - GET  /{uuid}                     - Buscar por UUID
                  - PUT  /{uuid}                     - Atualizar completo
                  - PATCH /{uuid}                    - Atualizar parcial
                  - DELETE /{uuid}                   - Deletar (soft-delete)

               2. CALCULOS (/api/calculos)
                  - POST /                           - Calcular individual
                  - POST /{uuidTabela}/simular       - Simular cálculo
                  - POST /{categoria}/lote           - Calcular em lote
                  - GET  /                           - Listar historico (pagination opcional)
                  - GET  /{uuid}                     - Buscar por UUID

               PARAMETROS COMUNS:
               - pagination: ?offset=0&limit=10
               - Filtro: ?categoria=COMERCIAL|INDUSTRIAL|PARTICULAR|PUBLICO
               - Combinado: ?offset=0&limit=10&categoria=COMERCIAL

               CATEGORIAS DISPONIVEIS:
               - COMERCIAL
               - INDUSTRIAL
               - PARTICULAR
               - PUBLICO

               DOCUMENTACAO:
               - /api/tabelas-tarifarias (documentacao integrada)
               - /api/calculos (documentacao integrada)

               VERSAO: 1.0.0
               DATA: 2026-02-19
               ========================================
               """;
    }
}
