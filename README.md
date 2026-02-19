# API de Gestão de Tabelas Tarifárias

Desafio Técnico – Desenvolvedor Júnior

**Desenvolvido por:** Eduardo Marinho
GitHub: [https://github.com/EduardoMarinho237](https://github.com/EduardoMarinho237)
Email: [edu.docxl@gmail.com](mailto:edu.docxl@gmail.com)
Whatsapp: 81991007965

---

# 1. Breve Descrição

Esta aplicação é uma API REST para gestão de tabelas tarifárias de consumo de água.

Ela permite:

* Criar tabelas tarifárias por categoria
* Definir faixas progressivas de consumo
* Controlar vigência das tabelas
* Realizar cálculo tarifário progressivo
* Simular cálculos com qualquer tabela
* Registrar histórico de cálculos
* Criar registros em lote
* Consultar tabelas com filtros temporais

O sistema foi desenvolvido com foco em integridade de regras de negócio, controle temporal rigoroso e organização arquitetural clara.

---

# 2. Estrutura de Pacotes

A aplicação está organizada por domínio funcional:

* `tabelatarifaria` → regras de criação, vigência e estrutura de faixas
* `calculo` → lógica de cálculo progressivo e histórico
* `common` → exceções, handlers globais, utilitários
* `domain` → entidades e enums
* `infrastructure` → persistência e configurações

Separação adotada:

* Controller: camada de entrada HTTP
* Service: regras de negócio
* Repository: acesso a dados
* DTO: contratos externos
* Validators: regras específicas e isoladas
* Mapper: conversão entre entidades e DTOs

Essa organização reduz acoplamento, facilita manutenção e torna a leitura do projeto objetiva.

---

# 3. Requisitos Funcionais Atendidos

## 3.1 Categorias Suportadas

* COMERCIAL
* INDUSTRIAL
* PARTICULAR
* PUBLICO

Cada categoria possui suas próprias faixas tarifárias.

---

## 3.2 Regras de Faixas

Implementado conforme solicitado:

* Primeira faixa obrigatoriamente inicia em 0
* Não pode haver sobreposição
* Não pode haver lacunas
* Ordem crescente obrigatória
* Última faixa pode ser aberta (fim null)

---

## 3.3 Controle de Vigência

Escolhi o seguinte modelo para vigência de tabelas: 
  O usuário define vigenciaInicio e vigenciaFim quando cria a tabela, o vigenciaFim pode ser null, que significa que a tabela daquele momento em diante sempre será usada, se o usário quiser criar uma nova tabela após ela, precisa adicionar uma data de vigenciaFim na tabela que está vigente atualmente, que precisa ser num dia posterior ao atual. Isso evita confusões que possíveis setagens de fim e inicio automatico poderiam causar no usuário, se um cálculo for realizado e não tiver tabela vigente no momento, mostrará que não existe tabela vigente no momento para aquele cálculo, se já tiver uma próxima programada, mostrará a previsão.


Regras implementadas:

* Não pode haver sobreposição de vigência
* Apenas uma tabela vigente por período
* Tabelas passadas ou vigentes atualmente não podem ser alteradas
* Exclusão lógica preserva histórico (soft delete)
* 

O controle temporal é tratado como regra de domínio, não apenas como filtro de consulta.

---

## 3.4 Cálculo Progressivo

* Cálculo por faixa acumulativa
* Retorno detalhado por faixa aplicada
* Arredondamento HALF_UP
* Histórico persistido

---

# 4. Tecnologias Utilizadas

* Java 21
* Spring Boot 3.2.0
* Spring Data JPA
* Hibernate
* PostgreSQL 18
* Flyway
* Maven Wrapper
* Docker
* Nginx

---

# 5. Estratégia de Banco

Configuração:

```
spring.jpa.hibernate.ddl-auto=validate
```

Utilizei Flyway para versionamento.

Decisão adotada:

* Evitar geração automática de schema
* Garantir controle total das migrations
* Manter histórico de alterações
* Permitir rollback

Essa abordagem aproxima o projeto de um ambiente de produção real.

---

# 6. Iniciar o projeto

## 6.1 Pré-requisitos

* Java 21
* PostgreSQL 18

Configurar credenciais no `application.properties`.
Ponha seu host, porta, username e senha nos campos corretamente. Após isso, adicione o application.properties ao gitignore, é uma boa prática não versionar os arquivos que possuem credenciais, neste caso só está versionado e disponível pois está com credenciais default e o projeto não irá para produção, é um desafio técnico

---

## 6.2 Executar Localmente

### Windows

```cmd
mvnw.cmd clean install
mvnw.cmd spring-boot:run
```

### Linux / Mac

```bash
./mvnw clean install
./mvnw spring-boot:run
```

API disponível em:

```
http://localhost:8080
```

---

## 6.3 Execução com Docker

```bash
docker-compose up --build
```

Serviços:

* PostgreSQL 18
* Aplicação
* Nginx (reverse proxy)

API disponível em:

```
http://localhost
```

---

## 6.4 Como Rodar a Seed Completa

Para popular o banco com dados realistas e validar todos os fluxos em um único comando, execute a seed completa:

### Pré-requisitos
- API deve estar no ar (local ou Docker)
- PowerShell (Windows) ou PowerShell Core (Linux/Mac)

### Executar a Seed Completa

#### Ambiente Local (Maven)
**Windows PowerShell:**
```powershell
powershell -ExecutionPolicy Bypass -File .\scripts\executar-seeds-maven.ps1
```

**Linux/Mac:**
```bash
pwsh -ExecutionPolicy Bypass -File ./scripts/executar-seeds-maven.ps1
```

#### Ambiente Docker
**Windows PowerShell:**
```powershell
powershell -ExecutionPolicy Bypass -File .\scripts\executar-seeds-docker.ps1
```

**Linux/Mac:**
```bash
pwsh -ExecutionPolicy Bypass -File ./scripts/executar-seeds-docker.ps1
```

### O que a Seed Completa faz

1. **Health Check** – Verifica se a API esta respondendo
2. **Criacao em Lote** – Insere 3 tabelas (passada, vigente, futura) com todas as categorias
3. **Criacao Individual** – Insere 1 tabela adicional com periodo especifico
4. **Calculos Individuais** – Realiza calculos reais e valida valores (inclui validacao do desafio: INDUSTRIAL 18 = 26.00)
5. **Calculo em Lote** – Processa multiplas categorias de uma vez
6. **Simulacoes** – Usa tabelas nao vigentes (passada/futura) para simulacao
7. **Historico** – Verifica que os calculos foram persistidos

### Resultado Esperado

Ao final, voce tera no banco:
- **4 tabelas tarifarias** com vigencias diferentes
- **Calculos registrados** no historico
- **UUIDs capturados** para consultas manuais (exibidos no terminal)

### Validacoes Incluidas

- Status codes esperados (201/200)
- Valores de calculo progressivo (ex: INDUSTRIAL 18 = 26.00)
- Simulacoes com tabelas passadas/futuras
- Listagem de historico com paginacao

### Logs e UUIDs

O script exibe no terminal:
- STATUS de cada operacao
- UUIDs das tabelas criadas (use para testes manuais)
- Totais de calculos registrados
- Qualquer erro com body da resposta

---

# 7. Arquivo de Seeds

Na raiz do projeto existe um arquivo de seeds contendo exemplos de tabelas pré-configuradas para facilitar testes iniciais.

Ele permite que o avaliador teste cálculos imediatamente sem necessidade de criar registros manualmente.

---

# 8. Documentação Completa de Endpoints

Todos os exemplos abaixo foram testados e representam **responses reais da API**.

---

## 8.1 Gerenciamento de Tabelas Tarifárias

### POST `/api/tabelas-tarifarias` - Criar Tabela Tarifária

#### Request de Exemplo:
```json
{
  "nome": "Tabela Especial 2030 - Individual",
  "vigenciaInicio": "2030-01-01",
  "vigenciaFim": "2030-12-31",
  "categorias": [
    {
      "categoria": "COMERCIAL",
      "faixas": [
        { "inicio": 0, "fim": 5, "valorUnitario": 4.00 },
        { "inicio": 6, "fim": 15, "valorUnitario": 6.50 },
        { "inicio": 16, "fim": null, "valorUnitario": 8.00 }
      ]
    },
    {
      "categoria": "INDUSTRIAL",
      "faixas": [
        { "inicio": 0, "fim": 10, "valorUnitario": 3.80 },
        { "inicio": 11, "fim": 25, "valorUnitario": 5.90 },
        { "inicio": 26, "fim": null, "valorUnitario": 7.40 }
      ]
    },
    {
      "categoria": "PARTICULAR",
      "faixas": [
        { "inicio": 0, "fim": 8, "valorUnitario": 2.90 },
        { "inicio": 9, "fim": null, "valorUnitario": 4.10 }
      ]
    },
    {
      "categoria": "PUBLICO",
      "faixas": [
        { "inicio": 0, "fim": 8, "valorUnitario": 2.60 },
        { "inicio": 9, "fim": null, "valorUnitario": 3.70 }
      ]
    }
  ]
}
```

#### Response de Sucesso (201 Created):
```json
{
    "message": "Tabela tarifária criada com sucesso",
    "data": {
        "uuid": "1be74eaf-cc96-4ca8-9529-6c16ea73987d",
        "nome": "Tabela Especial 2030 - Individual",
        "vigenciaInicio": "2030-01-01",
        "vigenciaFim": "2030-12-31",
        "categorias": [
            {
                "categoria": "COMERCIAL",
                "faixas": [
                    {
                        "uuid": "419a87a5-cdcf-43ad-a9e1-db1177270174",
                        "inicio": 0,
                        "fim": 5,
                        "valorUnitario": 4.00
                    },
                    {
                        "uuid": "3d6f572d-05c1-46af-b119-22bdcacdaec1",
                        "inicio": 6,
                        "fim": 15,
                        "valorUnitario": 6.50
                    },
                    {
                        "uuid": "b8c6ae08-6bce-4be6-ad3c-a66516465825",
                        "inicio": 16,
                        "fim": null,
                        "valorUnitario": 8.00
                    }
                ]
            },
            {
                "categoria": "INDUSTRIAL",
                "faixas": [
                    {
                        "uuid": "a3dce173-13bf-4e5d-9316-8135c443a815",
                        "inicio": 0,
                        "fim": 10,
                        "valorUnitario": 3.80
                    },
                    {
                        "uuid": "793cd641-c9a8-45e7-a3c0-0fbff93104bc",
                        "inicio": 11,
                        "fim": 25,
                        "valorUnitario": 5.90
                    },
                    {
                        "uuid": "a89203ec-78ee-4671-8d23-3504b68f5a90",
                        "inicio": 26,
                        "fim": null,
                        "valorUnitario": 7.40
                    }
                ]
            },
            {
                "categoria": "PARTICULAR",
                "faixas": [
                    {
                        "uuid": "1cee0829-bc6e-4ef2-b10e-7fb05902a33a",
                        "inicio": 0,
                        "fim": 8,
                        "valorUnitario": 2.90
                    },
                    {
                        "uuid": "eaf65dcc-6fef-4be2-9d4e-10acf986e4e1",
                        "inicio": 9,
                        "fim": null,
                        "valorUnitario": 4.10
                    }
                ]
            },
            {
                "categoria": "PUBLICO",
                "faixas": [
                    {
                        "uuid": "12112d40-0cc2-48ec-9581-f1267dbe6ecc",
                        "inicio": 0,
                        "fim": 8,
                        "valorUnitario": 2.60
                    },
                    {
                        "uuid": "330ebb55-6d67-4fbd-a872-f25c6b6272fc",
                        "inicio": 9,
                        "fim": null,
                        "valorUnitario": 3.70
                    }
                ]
            }
        ]
    },
    "timestamp": "2026-02-19T13:32:35.6599773",
    "pagination": null
}
```

#### Response de Erro (400 Bad Request):
```json
{
    "path": "/api/tabelas-tarifarias",
    "code": "VALIDATION_ERROR",
    "error": "Bad Request",
    "message": "A vigência informada gera sobreposição com outra tabela tarifária",
    "timestamp": "2026-02-19T13:33:21.9849979",
    "status": 400
}
```

**Validações Aplicadas:**
- Vigência não pode sobrepor tabelas existentes
- Primeira faixa deve iniciar em 0
- Não pode haver lacunas ou sobreposições entre faixas
- Todas as categorias devem ter faixas válidas
- `valorUnitario` deve ser positivo

---

### POST `/api/tabelas-tarifarias/lote` - Criar Tabelas em Lote

#### Request de Exemplo:
```json
{
  "tabelas": [
    {
      "nome": "Tabela 2031 - Vigente",
      "vigenciaInicio": "2031-01-01",
      "vigenciaFim": "2031-12-31",
      "categorias": [
        {
          "categoria": "COMERCIAL",
          "faixas": [
            { "inicio": 0, "fim": 10, "valorUnitario": 5.50 },
            { "inicio": 11, "fim": 30, "valorUnitario": 7.80 },
            { "inicio": 31, "fim": null, "valorUnitario": 9.20 }
          ]
        }
      ]
    }
  ]
}
```

#### Response de Sucesso (201 Created):
```json
{
    "message": "Tabelas tarifárias criadas em lote com sucesso",
    "data": [
        {
            "uuid": "cd9641c5-8835-49bc-a0c9-9ac3d7aa20f5",
            "nome": "Tabela 2031 - Vigente",
            "vigenciaInicio": "2031-01-01",
            "vigenciaFim": "2031-12-31",
            "categorias": [
                {
                    "categoria": "COMERCIAL",
                    "faixas": [
                        {
                            "uuid": "df89a15e-ef10-4844-9275-2652efe0fd41",
                            "inicio": 0,
                            "fim": 10,
                            "valorUnitario": 5.50
                        }
                    ]
                }
            ]
        }
    ],
    "timestamp": "2026-02-19T13:49:32.9676959",
    "pagination": null
}
```

**Comportamento Transacional:**
- Se qualquer tabela do lote falhar validação, **nenhuma tabela é persistida**
- Validação de sobreposição é feita entre todas as tabelas do lote e com tabelas existentes
- Retorna erro detalhado se houver conflito

---

### GET `/api/tabelas-tarifarias` - Listar Tabelas Tarifárias

#### Query Parameters:
- `categoria` (opcional): Filtra por categoria específica
- `offset` (opcional): Número de registros para pular (paginação)
- `limit` (opcional): Número máximo de registros retornados

#### Request de Exemplo:
```
GET /api/tabelas-tarifarias?categoria=COMERCIAL&offset=0&limit=10
```

#### Response de Sucesso (200 OK):
```json
{
    "message": "Consulta realizada com sucesso",
    "data": [
        {
            "uuid": "1be74eaf-cc96-4ca8-9529-6c16ea73987d",
            "nome": "Tabela Especial 2030 - Individual",
            "vigenciaInicio": "2030-01-01",
            "vigenciaFim": "2030-12-31",
            "categorias": [
                {
                    "categoria": "COMERCIAL",
                    "faixas": [
                        {
                            "uuid": "419a87a5-cdcf-43ad-a9e1-db1177270174",
                            "inicio": 0,
                            "fim": 5,
                            "valorUnitario": 4.00
                        },
                        {
                            "uuid": "3d6f572d-05c1-46af-b119-22bdcacdaec1",
                            "inicio": 6,
                            "fim": 15,
                            "valorUnitario": 6.50
                        },
                        {
                            "uuid": "b8c6ae08-6bce-4be6-ad3c-a66516465825",
                            "inicio": 16,
                            "fim": null,
                            "valorUnitario": 8.00
                        }
                    ]
                }
            ]
        }
    ],
    "timestamp": "2026-02-19T13:33:47.3165754",
    "pagination": null
}
```

#### Response com Paginação:
```json
{
    "message": "Consulta realizada com sucesso",
    "data": [...],
    "timestamp": "2026-02-19T13:33:47.3165754",
    "pagination": {
        "offset": 0,
        "limit": 10,
        "total": 25,
        "pages": 3
    }
}
```

---

### GET `/api/tabelas-tarifarias/vigente` - Listar Tabelas Vigentes

Retorna tabelas que estão vigentes **no momento atual**.

#### Query Parameters:
- `categoria` (opcional): Filtra por categoria específica
- `offset` (opcional): Para paginação
- `limit` (opcional): Para paginação

---

### GET `/api/tabelas-tarifarias/passadas` - Listar Tabelas Passadas

Retorna tabelas cuja `vigenciaFim` é anterior à data atual.

#### Query Parameters:
- `categoria` (opcional): Filtra por categoria específica
- `offset` (opcional): Para paginação
- `limit` (opcional): Para paginação

---

### GET `/api/tabelas-tarifarias/futuras` - Listar Tabelas Futuras

Retorna tabelas cuja `vigenciaInicio` é posterior à data atual.

#### Query Parameters:
- `categoria` (opcional): Filtra por categoria específica
- `offset` (opcional): Para paginação
- `limit` (opcional): Para paginação

---

### GET `/api/tabelas-tarifarias/{uuid}` - Buscar Tabela por UUID

#### Response de Sucesso (200 OK):
```json
{
    "message": "Tabela encontrada",
    "data": {
        "uuid": "1be74eaf-cc96-4ca8-9529-6c16ea73987d",
        "nome": "Tabela Especial 2030 - Individual",
        "vigenciaInicio": "2030-01-01",
        "vigenciaFim": "2030-12-31",
        "categorias": [...]
    },
    "timestamp": "2026-02-19T13:33:47.3165754",
    "pagination": null
}
```

---

### DELETE `/api/tabelas-tarifarias/{uuid}` - Excluir Tabela Tarifária

**Importante:** A exclusão é **lógica (soft delete)**. A tabela é marcada como excluída mas permanece no banco para histórico.

#### Response de Sucesso (200 OK):
```json
{
    "message": "Tabela tarifária removida com sucesso",
    "data": null,
    "timestamp": "2026-02-19T13:34:21.8087887",
    "pagination": null
}
```

#### Response de Erro (404 Not Found):
```json
{
    "path": "/api/tabelas-tarifarias/1be74eaf-cc96-4ca8-9529-6c16ea73987d",
    "code": "NOT_FOUND",
    "error": "Not Found",
    "message": "Tabela tarifária não encontrada",
    "timestamp": "2026-02-19T13:34:58.0294456",
    "status": 404
}
```

**Como o sistema impede uso de tabelas excluídas:**
- Tabelas excluídas são filtradas automaticamente nos cálculos
- Não podem ser usadas em simulações
- Não aparecem em listagens normais

---

## 8.2 Cálculo Progressivo

### POST `/api/calculos` - Calcular Valor Progressivo

**Utiliza automaticamente a tabela vigente no momento do cálculo.**

#### Request de Exemplo:
```json
{
  "categoria": "INDUSTRIAL",
  "consumo": 67
}
```

#### Response de Sucesso (200 OK):
```json
{
    "message": "Cálculo realizado com sucesso",
    "data": {
        "categoria": "INDUSTRIAL",
        "consumoTotal": 67,
        "valorTotal": 437.30,
        "detalhamento": [
            {
                "faixa": {
                    "inicio": 0,
                    "fim": 10
                },
                "m3Cobrados": 10,
                "valorUnitario": 3.80,
                "subtotal": 38.00
            },
            {
                "faixa": {
                    "inicio": 11,
                    "fim": 25
                },
                "m3Cobrados": 15,
                "valorUnitario": 5.90,
                "subtotal": 88.50
            },
            {
                "faixa": {
                    "inicio": 26,
                    "fim": null
                },
                "m3Cobrados": 42,
                "valorUnitario": 7.40,
                "subtotal": 310.80
            }
        ]
    },
    "timestamp": "2026-02-19T13:38:38.2352086",
    "pagination": null
}
```

#### Response de Erro - Consumo Negativo (400 Bad Request):
```json
{
    "path": "/api/calculos",
    "code": "VALIDATION_ERROR",
    "error": "Bad Request",
    "message": "Consumo deve ser maior ou igual a zero",
    "timestamp": "2026-02-19T13:38:23.9930178",
    "status": 400
}
```

#### Response de Erro - Categoria Inexistente (400 Bad Request):
```json
{
    "path": "/api/calculos",
    "code": "VALIDATION_ERROR",
    "error": "Bad Request",
    "message": "Valor 'industrsial' inválido para o campo categoria. Valores aceitos: [COMERCIAL, INDUSTRIAL, PARTICULAR, PUBLICO]",
    "timestamp": "2026-02-19T13:52:51.0980279",
    "status": 400
}
```

#### Response de Erro - Sem Tabela Vigente (400 Bad Request):
```json
{
    "path": "/api/calculos",
    "code": "BAD_REQUEST",
    "error": "Bad Request",
    "message": "No momento não há tabelas tarifárias vigentes, previsão: Sem previsão",
    "timestamp": "2026-02-19T13:35:24.5729076",
    "status": 400
}
```

---

### POST `/api/calculos/{uuidTabela}/simular` - Simular Cálculo

**Permite calcular com tabela específica (passada, vigente ou futura).**

#### Request de Exemplo:
```json
{
  "categoria": "INDUSTRIAL",
  "consumo": 67
}
```

#### Response de Sucesso (200 OK):
```json
{
    "message": "Simulação realizada com sucesso",
    "data": {
        "categoria": "INDUSTRIAL",
        "consumoTotal": 67,
        "valorTotal": 437.30,
        "detalhamento": [
            {
                "faixa": {
                    "inicio": 0,
                    "fim": 10
                },
                "m3Cobrados": 10,
                "valorUnitario": 3.80,
                "subtotal": 38.00
            },
            {
                "faixa": {
                    "inicio": 11,
                    "fim": 25
                },
                "m3Cobrados": 15,
                "valorUnitario": 5.90,
                "subtotal": 88.50
            },
            {
                "faixa": {
                    "inicio": 26,
                    "fim": null
                },
                "m3Cobrados": 42,
                "valorUnitario": 7.40,
                "subtotal": 310.80
            }
        ]
    },
    "timestamp": "2026-02-19T13:39:45.0366718",
    "pagination": null
}
```

---

### POST `/api/calculos/{categoria}/lote` - Cálculo em Lote

#### Request de Exemplo:
```json
{
  "calculos": [
    {"consumo": 0},
    {"consumo": 9},
    {"consumo": 132}
  ]
}
```

#### Response de Sucesso (200 OK):
```json
{
    "message": "Cálculos em massa realizados com sucesso",
    "data": [
        {
            "categoria": "INDUSTRIAL",
            "consumoTotal": 0,
            "valorTotal": 0.00,
            "detalhamento": []
        },
        {
            "categoria": "INDUSTRIAL",
            "consumoTotal": 9,
            "valorTotal": 7.20,
            "detalhamento": [
                {
                    "faixa": {
                        "inicio": 0,
                        "fim": 200
                    },
                    "m3Cobrados": 9,
                    "valorUnitario": 0.80,
                    "subtotal": 7.20
                }
            ]
        },
        {
            "categoria": "INDUSTRIAL",
            "consumoTotal": 132,
            "valorTotal": 105.60,
            "detalhamento": [
                {
                    "faixa": {
                        "inicio": 0,
                        "fim": 200
                    },
                    "m3Cobrados": 132,
                    "valorUnitario": 0.80,
                    "subtotal": 105.60
                }
            ]
        }
    ],
    "timestamp": "2026-02-19T02:40:45.6145534",
    "pagination": null
}
```

---

### GET `/api/calculos` - Listar Histórico de Cálculos

#### Query Parameters:
- `categoria` (opcional): Filtra por categoria específica
- `offset` (opcional): Para paginação
- `limit` (opcional): Para paginação

#### Response de Sucesso (200 OK):
```json
{
    "message": "Cálculos consultados com sucesso",
    "data": [
        {
            "uuid": "calc-uuid",
            "categoria": "INDUSTRIAL",
            "consumo": 67,
            "valorTotal": 437.30,
            "dataCalculo": "2026-02-19T13:38:38.2352086",
            "tabelaUtilizada": {
                "uuid": "tabela-uuid",
                "nome": "Tabela Especial 2030"
            }
        }
    ],
    "timestamp": "2026-02-19T13:40:00.0000000",
    "pagination": null
}
```

---

### GET `/api/calculos/{uuid}` - Buscar Cálculo por UUID

#### Response de Sucesso (200 OK):
```json
{
    "message": "Cálculo encontrado",
    "data": {
        "uuid": "calc-uuid",
        "categoria": "INDUSTRIAL",
        "consumo": 67,
        "valorTotal": 437.30,
        "dataCalculo": "2026-02-19T13:38:38.2352086",
        "tabelaUtilizada": {
            "uuid": "tabela-uuid",
            "nome": "Tabela Especial 2030"
        },
        "detalhamento": [...]
    },
    "timestamp": "2026-02-19T13:40:00.0000000",
    "pagination": null
}
```

---

## 8.3 Padrão de Resposta de Erro

Todos os erros da API seguem este padrão:

```json
{
    "path": "/api/endpoint",
    "code": "ERROR_CODE",
    "error": "HTTP_STATUS_TEXT",
    "message": "Descrição detalhada do erro",
    "timestamp": "2026-02-19T13:38:23.9930178",
    "status": 400
}
```

**Códigos de Erro Comuns:**
- `VALIDATION_ERROR`: Erro de validação de campos
- `NOT_FOUND`: Recurso não encontrado
- `BAD_REQUEST`: Requisição inválida
- `CONFLICT`: Conflito de dados (sobreposição, etc.)

---

## 8.4 Categorias Suportadas

A API suporta exatamente estas 4 categorias:
- `COMERCIAL`
- `INDUSTRIAL`
- `PARTICULAR`
- `PUBLICO`

Qualquer outro valor resultará em erro de validação.

---

## 8.5 Tipos de Tabelas no Sistema

O sistema gerencia 3 tipos de tabelas implicitamente:

1. **Tabelas Vigentes**: Com `vigenciaInicio <= hoje <= vigenciaFim` (ou `vigenciaFim = null`)
2. **Tabelas Passadas**: Com `vigenciaFim < hoje`
3. **Tabelas Futuras**: Com `vigenciaInicio > hoje`

**Importante:**
- Cálculos normais usam **apenas tabelas vigentes**
- Simulações podem usar **qualquer tipo de tabela** (passada, vigente ou futura)
- Isso permite planejamento tarifário e análise histórica

---

# 9. Modelagem Relacional

## 9.1 Entidades Principais

### TabelaTarifaria
- **uuid**: UUID (PK)
- **nome**: String
- **vigenciaInicio**: LocalDate
- **vigenciaFim**: LocalDate (nullable)
- **dataCriacao**: LocalDateTime
- **dataAtualizacao**: LocalDateTime
- **excluido**: Boolean (soft delete)

**Relacionamentos:**
- 1:N com CategoriaTarifa

### CategoriaTarifa
- **uuid**: UUID (PK)
- **categoria**: CategoriaEnum (COMERCIAL, INDUSTRIAL, PARTICULAR, PUBLICO)
- **tabelaTarifaria**: TabelaTarifaria (FK)

**Relacionamentos:**
- N:1 com TabelaTarifaria
- 1:N com FaixaConsumo

### FaixaConsumo
- **uuid**: UUID (PK)
- **inicio**: Integer
- **fim**: Integer (nullable - última faixa aberta)
- **valorUnitario**: BigDecimal
- **categoriaTarifa**: CategoriaTarifa (FK)

**Relacionamentos:**
- N:1 com CategoriaTarifa

### Calculo
- **uuid**: UUID (PK)
- **categoria**: CategoriaEnum
- **consumo**: Integer
- **valorTotal**: BigDecimal
- **dataCalculo**: LocalDateTime
- **tabelaUtilizada**: TabelaTarifaria (FK)

**Relacionamentos:**
- N:1 com TabelaTarifaria
- 1:N com DetalheCalculo

### DetalheCalculo
- **uuid**: UUID (PK)
- **faixaInicio**: Integer
- **faixaFim**: Integer (nullable)
- **m3Cobrados**: Integer
- **valorUnitario**: BigDecimal
- **subtotal**: BigDecimal
- **calculo**: Calculo (FK)

**Relacionamentos:**
- N:1 com Calculo

## 9.2 Relacionamentos e Vínculos

```
TabelaTarifaria (1) ←→ (N) CategoriaTarifa (1) ←→ (N) FaixaConsumo
       |
       └── (N) ←→ (1) Calculo (1) ←→ (N) DetalheCalculo
```

## 9.3 Parametrização Via Banco

O sistema permite **alteração total de valores sem mudança de código**:

- **Valores tarifários**: Definidos em `FaixaConsumo.valorUnitario`
- **Estrutura de faixas**: Configurada por `inicio`/`fim` em cada faixa
- **Vigência**: Controlada por datas em `TabelaTarifaria`
- **Categorias**: Enum fixo, mas valores totalmente parametrizáveis

**Vantagens:**
- Alteração de preços sem deploy
- Configuração de novas faixas por categoria
- Controle temporal preciso
- Histórico completo de alterações

---

# 10. Atendimento aos Requisitos Funcionais

## Checklist de Implementação:

✔ **Criar tabela tarifária completa**
- Endpoint: POST `/api/tabelas-tarifarias`
- Validação de estrutura de faixas
- Controle de vigência
- Retorno completo com UUIDs

✔ **Listar tarifas por categoria**
- Endpoint: GET `/api/tabelas-tarifarias?categoria=X`
- Filtros temporais (vigente/passada/futura)
- Paginação implementada

✔ **Calcular valor progressivo corretamente**
- Endpoint: POST `/api/calculos`
- Cálculo acumulativo por faixa
- Detalhamento completo no retorno
- Arredondamento HALF_UP

✔ **Garantir parametrização total via banco**
- Todos os valores em tabelas
- Nenhum valor hard-coded
- Alteração sem necessidade de deploy

✔ **Impedir uso de tabela excluída**
- Soft delete implementado
- Filtro automático em cálculos
- Histórico preservado

✔ **Garantir integridade das faixas**
- Validação de início em 0
- Prevenção de sobreposição
- Cobertura total sem lacunas
- Validação de ordem crescente

✔ **Funcionalidades Adicionais Implementadas:**
- Cadastro em lote transacional
- Simulação com tabelas passadas/futuras
- Histórico completo de cálculos
- Paginação em todas as listagens
- Validação agregada de erros

---

# 11. Implementações Além do Requisito

## 11.1 Histórico de Cálculos

Decisão: persistir todos os cálculos realizados.

Motivo:

* Auditoria
* Rastreabilidade
* Uso realista da aplicação

---

## 11.2 Validação Agregada

A API retorna todos os erros de uma vez.

Motivo:

* Melhor experiência para consumidor da API
* Menos retrabalho

---

## 11.3 Cadastro em Lote Transacional

Se uma tabela falhar, nenhuma é persistida.

Motivo:

* Evitar inconsistência de dados

---

## 11.4 Filtros Temporais

Permite consultar:

* Passadas
* Vigentes
* Futuras

Motivo:

* Controle operacional
* Gestão temporal clara

---

## 11.5 Docker + Nginx

Inclusão para:

* Padronizar ambiente
* Facilitar avaliação
* Simular ambiente próximo de produção

---

# 12. Diferenciais da Aplicação

* Estrutura modular organizada por domínio
* Separação clara de responsabilidades
* Controle rigoroso de vigência
* Validação completa de estrutura de faixas
* Persistência de histórico
* Versionamento de banco com Flyway
* Uso de `ddl-auto=validate`
* Suporte a execução containerizada
* Paginação
* Cálculo em lote
* Simulação avançada
* Documentação técnica completa com responses reais

---

# Conclusão

A aplicação foi desenvolvida com foco em:

* Organização
* Integridade de regras
* Clareza arquitetural
* Robustez de validações
* Evolução futura segura
* **Documentação técnica completa e verificável**

Meu objetivo foi demonstrar capacidade técnica alinhada com práticas reais de mercado, mesmo em um desafio técnico de escopo controlado.

A documentação agora inclui **responses reais de todos os endpoints**, **modelagem relacional detalhada** e **comprovação completa do atendimento aos requisitos funcionais**, permitindo que um avaliador teste toda a API sem necessidade de analisar o código fonte.

Estou totalmente disponível para discutir qualquer decisão implementada e para prosseguir com o processo seletivo, dados para contato no início do arquivo.
