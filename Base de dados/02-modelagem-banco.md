# 02 — Modelagem de Banco de Dados (SQLite)

> **Sistema:** e-SUS Helper PET  
> **Banco:** SQLite (local, embarcado, arquivo único)  
> **Runtime alvo:** Java 21 (JDBC / driver SQLite)  
> **Papel do documento:** modelagem lógica e física do banco local, com dicionário de dados e DDL versionável.  
> **Documentos relacionados:** [[01-requisitos-sistema]] · [[03-regras-arquitetura-testes]]

---

## 1. Regra de escopo da modelagem (nítida)

A arquitetura do banco **já prevê a existência dos 7 indicadores da APS**, pois cada indicador terá análises, critérios e métricas diferentes quando for implementado:

| `tipo_indicador` (valor canônico) | Status na Fase 1 | Observação |
|---|---|---|
| `GESTACAO_PUERPERIO` | **Ativo (único analisado)** | Foco inicial no ciclo gestacional (DUM até 294 dias). Práticas I/J ficam desativadas por feature flag na aplicação. |
| `DESENVOLVIMENTO_INFANTIL` | Previsto (não ativo) | Apenas valor permitido/registrável em `tipo_indicador`; sem análise ativa e sem tabela específica nesta fase. |
| `PESSOA_IDOSA` | Previsto (não ativo) | Apenas valor permitido/registrável em `tipo_indicador`; sem análise ativa e sem tabela específica nesta fase. |
| `DIABETES` | Previsto (não ativo) | Apenas valor permitido/registrável em `tipo_indicador`; sem análise ativa e sem tabela específica nesta fase. |
| `HIPERTENSAO` | Previsto (não ativo) | Apenas valor permitido/registrável em `tipo_indicador`; sem análise ativa e sem tabela específica nesta fase. |
| `SAUDE_DA_MULHER` | Previsto (não ativo) | Apenas valor permitido/registrável em `tipo_indicador`; sem análise ativa e sem tabela específica nesta fase. |
| `SAUDE_BUCAL` | Previsto (não ativo) | Apenas valor permitido/registrável em `tipo_indicador`; sem análise ativa e sem tabela específica nesta fase. |

**Decisão de modelagem (Fase 1):**
- Não criar tabelas vazias para os 6 indicadores inativos.
- Manter uma base comum (`importacao_lote`, `cidadao_registro_base`, `avaliacao_criterio_indicador`) que aceite todos os 7 indicadores.
- Criar apenas a tabela específica do indicador ativo: `detalhe_gestacao_puerperio` (1:1 com `cidadao_registro_base` quando `tipo_indicador = 'GESTACAO_PUERPERIO'`).
- Cada indicador futuro receberá sua própria tabela de detalhe em migração própria (ex.: `detalhe_diabetes`), com colunas e métricas específicas, sem quebrar o núcleo.

---

## 2. Princípios de design

- **SQLite local-first:** banco único no disco da estação, sem servidor, sem tráfego externo (RNF04).
- **Extensibilidade por composição:** dados comuns no registro base + detalhe específico por indicador + critérios avaliados em tabela filha.
- **Sem engessar análises futuras:** `avaliacao_criterio_indicador` usa `codigo_criterio`/`descricao_criterio` livres por indicador; novos indicadores não exigem alteração estrutural da tabela de critérios.
- **Rastreabilidade/auditoria:** evidência bruta do CSV e justificativa da regra persistidas por critério (RF13).
- **Baixo consumo:** tipos simples, índices focados em busca ativa, modo WAL para leitura concorrente local (RNF08).
- **Integridade:** chaves estrangeiras ativas, `CHECK` para domínios controlados, datas em formato canônico ISO-8601 (`YYYY-MM-DD` / `YYYY-MM-DD HH:MM:SS`) para ordenação/comparação segura no SQLite.

---

## 3. Modelo lógico (visão)

| Entidade | Papel | Cardinalidade |
|---|---|---|
| `importacao_lote` | Metadados do arquivo CSV importado e do contexto da equipe/unidade | 1 lote -> N registros base |
| `cidadao_registro_base` | Dados cadastrais/comuns da linha importada + resumo de pontuação | 1 registro -> 0..1 detalhe gestação; 1 registro -> N critérios |
| `detalhe_gestacao_puerperio` | Dados específicos da análise de gestação/puerpério (Fase 1) | 0..1 por registro base (somente quando indicador = GESTACAO_PUERPERIO) |
| `avaliacao_criterio_indicador` | Resultado por critério/prática (A..K no gestante, futuros códigos em outros indicadores) | N por registro base |
| `log_auditoria_lgpd` | Trilha local de limpeza/exportação/ações de privacidade | Independente (sem FK com cidadão para minimizar retenção de vínculo) |

**Extensão futura (não criada na Fase 1):** para cada novo indicador ativo, adicionar uma tabela `detalhe_<indicador>` com chave primária/estrangeira `cidadao_registro_id` (1:1), contendo apenas campos próprios daquele domínio.

---

## 4. Diagrama MER (Mermaid)

```mermaid
erDiagram
    IMPORTACAO_LOTE ||--o{ CIDADAO_REGISTRO_BASE : "contem"
    CIDADAO_REGISTRO_BASE ||--o| DETALHE_GESTACAO_PUERPERIO : "detalha_quando_gestacao"
    CIDADAO_REGISTRO_BASE ||--o{ AVALIACAO_CRITERIO_INDICADOR : "possui_criterios"

    IMPORTACAO_LOTE {
        INTEGER id PK
        TEXT nome_arquivo_original
        TEXT tipo_indicador "7 indicadores permitidos"
        TEXT status_processamento "PROCESSADO|NAO_ATIVO_FASE_ATUAL|ERRO_LAYOUT"
        TEXT data_geracao_relatorio "YYYY-MM-DD"
        TEXT unidade_saude
        TEXT equipe_nome
        TEXT equipe_ine
        TEXT tipo_equipe_aplicado "eSF_70|eAP_76|NAO_INFORMADO"
        TEXT usuario_gerador
        INTEGER offset_detectado
        TEXT data_hora_importacao "YYYY-MM-DD HH:MM:SS"
    }

    CIDADAO_REGISTRO_BASE {
        INTEGER id PK
        INTEGER lote_id FK
        TEXT tipo_indicador "7 indicadores permitidos"
        TEXT nome_cidada
        TEXT cpf
        TEXT cns
        TEXT data_nascimento "YYYY-MM-DD"
        TEXT microarea
        INTEGER pontuacao_obtida
        INTEGER pontuacao_maxima
        REAL percentual_atingido
        TEXT classificacao_desempenho "OTIMO|BOM|SUFICIENTE|REGULAR"
        TEXT rastreio_profissional_json
    }

    DETALHE_GESTACAO_PUERPERIO {
        INTEGER cidadao_registro_id PK,FK
        TEXT dum "YYYY-MM-DD"
        TEXT dpp_dum "YYYY-MM-DD"
        TEXT dpp_eco "YYYY-MM-DD"
        INTEGER ig_semanas
        INTEGER ig_dias
        TEXT risco_gestacional
        TEXT status_ciclo "GESTANTE_ATIVA|CICLO_ENCERRADO|POSSIVEL_ABORTO_ABANDONO"
    }

    AVALIACAO_CRITERIO_INDICADOR {
        INTEGER id PK
        INTEGER cidadao_registro_id FK
        TEXT tipo_indicador "7 indicadores permitidos"
        TEXT codigo_criterio "ex: A..K (gestacao)"
        TEXT descricao_criterio
        TEXT status_avaliacao "CONCLUIDO|PENDENTE|ATENCAO_REVISAR|AGUARDANDO_JANELA|NAO_SE_APLICA"
        INTEGER pontos_obtidos
        INTEGER pontos_possiveis
        TEXT evidencia_bruta_csv
        TEXT justificativa_regra
    }

    LOG_AUDITORIA_LGPD {
        INTEGER id PK
        TEXT acao
        TEXT data_hora "YYYY-MM-DD HH:MM:SS"
        TEXT detalhes_anonimizados
    }
```

---

## 5. Dicionário de dados

### 5.1 `importacao_lote`

Metadados do arquivo `.csv` importado e do contexto de processamento.

| Coluna | Tipo SQLite | Nulo | Chave/Regra | Descrição |
|---|---|---:|---|---|
| `id` | INTEGER | NÃO | PK AUTOINCREMENT | Identificador do lote de importação. |
| `nome_arquivo_original` | TEXT | NÃO | — | Nome original do arquivo selecionado pelo usuário. |
| `tipo_indicador` | TEXT | NÃO | CHECK (7 valores APS) | Indicador alvo do lote (`GESTACAO_PUERPERIO`, `DESENVOLVIMENTO_INFANTIL`, `PESSOA_IDOSA`, `DIABETES`, `HIPERTENSAO`, `SAUDE_DA_MULHER`, `SAUDE_BUCAL`). |
| `status_processamento` | TEXT | NÃO | CHECK (`PROCESSADO`, `NAO_ATIVO_FASE_ATUAL`, `ERRO_LAYOUT`) | Resultado do processamento do lote. |
| `data_geracao_relatorio` | TEXT | SIM | formato canônico ISO-8601 `YYYY-MM-DD` | Data de geração do relatório no PEC (quando disponível no CSV/metadado). |
| `unidade_saude` | TEXT | SIM | — | Unidade de saúde do relatório. |
| `equipe_nome` | TEXT | SIM | — | Nome da equipe. |
| `equipe_ine` | TEXT | SIM | — | INE da equipe. |
| `tipo_equipe_aplicado` | TEXT | SIM | CHECK (`eSF_70`, `eAP_76`, `NAO_INFORMADO`) | Tipo de equipe aplicado no cálculo (RF02). |
| `usuario_gerador` | TEXT | SIM | — | Usuário/operador local que realizou a importação (quando informado). |
| `offset_detectado` | INTEGER | SIM | — | Offset de colunas detectado na ingestão (RNF02). `0` = sem deslocamento. |
| `data_hora_importacao` | TEXT | NÃO | padrão brasileiro `YYYY-MM-DD HH:MM:SS` | Data/hora local da importação. |

### 5.2 `cidadao_registro_base`

Dados cadastrais comuns do cidadão/linha do CSV e resumo de pontuação (comum a qualquer indicador).

| Coluna | Tipo SQLite | Nulo | Chave/Regra | Descrição |
|---|---|---:|---|---|
| `id` | INTEGER | NÃO | PK AUTOINCREMENT | Identificador do registro base. |
| `lote_id` | INTEGER | NÃO | FK -> `importacao_lote(id)` | Lote de origem. |
| `tipo_indicador` | TEXT | NÃO | CHECK (7 valores APS) | Indicador do registro (redundância controlada para filtros/validação). |
| `nome_cidada` | TEXT | SIM | — | Nome do cidadão. |
| `cpf` | TEXT | SIM | — | CPF (texto para preservar zeros). |
| `cns` | TEXT | SIM | — | CNS (texto para preservar zeros). |
| `data_nascimento` | TEXT | SIM | formato canônico ISO-8601 `YYYY-MM-DD` | Data de nascimento. |
| `microarea` | TEXT | SIM | — | Microárea da equipe. |
| `pontuacao_obtida` | INTEGER | SIM | >= 0 | Pontos obtidos nas práticas aplicáveis. |
| `pontuacao_maxima` | INTEGER | SIM | >= 0 | Pontos máximos aplicáveis (denominador ajustado). |
| `percentual_atingido` | REAL | SIM | 0 a 100 | Percentual de atingimento (RF14). |
| `classificacao_desempenho` | TEXT | SIM | CHECK (`OTIMO`, `BOM`, `SUFICIENTE`, `REGULAR`) | Classificação do desempenho. |
| `rastreio_profissional_json` | TEXT | SIM | JSON em texto | Rastreio de profissional/atendimentos (RF12) em formato JSON. |

### 5.3 `detalhe_gestacao_puerperio`

Detalhe específico do indicador **Gestação e Puerpério** (Fase 1). Relação 1:1 com `cidadao_registro_base`.

| Coluna | Tipo SQLite | Nulo | Chave/Regra | Descrição |
|---|---|---:|---|---|
| `cidadao_registro_id` | INTEGER | NÃO | PK, FK -> `cidadao_registro_base(id)` | Vínculo 1:1 com o registro base. |
| `dum` | TEXT | SIM | formato canônico ISO-8601 `YYYY-MM-DD` | Data da Última Menstruação. |
| `dpp_dum` | TEXT | SIM | formato canônico ISO-8601 `YYYY-MM-DD` | DPP calculada pela DUM (quando disponível). |
| `dpp_eco` | TEXT | SIM | formato canônico ISO-8601 `YYYY-MM-DD` | DPP por ecografia (quando disponível). |
| `ig_semanas` | INTEGER | SIM | >= 0 | Idade gestacional em semanas (RF01). |
| `ig_dias` | INTEGER | SIM | >= 0 | Idade gestacional em dias (RF01). |
| `risco_gestacional` | TEXT | SIM | — | Risco gestacional informado no CSV (quando houver). |
| `status_ciclo` | TEXT | SIM | CHECK (`GESTANTE_ATIVA`, `CICLO_ENCERRADO`, `POSSIVEL_ABORTO_ABANDONO`) | Situação do ciclo gestacional/alerta (RF01/RF02). |

**Regra de integridade de negócio (aplicação):** só deve existir linha nesta tabela quando `cidadao_registro_base.tipo_indicador = 'GESTACAO_PUERPERIO'`.

### 5.4 `avaliacao_criterio_indicador`

Critérios/práticas avaliados por registro. Estrutura genérica para suportar critérios diferentes por indicador.

| Coluna | Tipo SQLite | Nulo | Chave/Regra | Descrição |
|---|---|---:|---|---|
| `id` | INTEGER | NÃO | PK AUTOINCREMENT | Identificador da avaliação. |
| `cidadao_registro_id` | INTEGER | NÃO | FK -> `cidadao_registro_base(id)` | Registro base avaliado. |
| `tipo_indicador` | TEXT | NÃO | CHECK (7 valores APS) | Indicador do critério (facilita consultas/auditoria). |
| `codigo_criterio` | TEXT | NÃO | — | Código do critério (ex.: `A`..`K` para gestação; outros códigos nos indicadores futuros). |
| `descricao_criterio` | TEXT | SIM | — | Descrição legível do critério. |
| `status_avaliacao` | TEXT | NÃO | CHECK (`CONCLUIDO`, `PENDENTE`, `ATENCAO_REVISAR`, `AGUARDANDO_JANELA`, `NAO_SE_APLICA`) | Estado do critério. |
| `pontos_obtidos` | INTEGER | NÃO | >= 0 | Pontos obtidos no critério. |
| `pontos_possiveis` | INTEGER | NÃO | >= 0 | Pontos possíveis do critério (0 quando não aplicável, conforme regra). |
| `evidencia_bruta_csv` | TEXT | SIM | — | Valor bruto extraído do CSV (RF13). |
| `justificativa_regra` | TEXT | SIM | — | Explicação do cálculo/decisão (janela, contagem, motivo de pendência). |

**Observação de uso (Fase 1):** para `GESTACAO_PUERPERIO`, `codigo_criterio` esperado = `A`, `B`, `C`, `D`, `E`, `F`, `G`, `H`, `K` (I/J apenas quando feature flag de puerpério for ativada em fase futura).

### 5.5 `log_auditoria_lgpd`

Registro local de ações de privacidade/operação (sem dados sensíveis do cidadão).

| Coluna | Tipo SQLite | Nulo | Chave/Regra | Descrição |
|---|---|---:|---|---|
| `id` | INTEGER | NÃO | PK AUTOINCREMENT | Identificador do log. |
| `acao` | TEXT | NÃO | — | Ação executada (ex.: `LIMPEZA_CSV_TEMP`, `EXPORTACAO_BUSCA_ATIVA_XLSX`, `EXPORTACAO_BUSCA_ATIVA_PDF`). |
| `data_hora` | TEXT | NÃO | padrão brasileiro `YYYY-MM-DD HH:MM:SS` | Data/hora local da ação. |
| `detalhes_anonimizados` | TEXT | SIM | — | Detalhes técnicos sem PII (ex.: quantidade de arquivos removidos, tipo de filtro usado). |

---

## 6. Índices e desempenho (Busca Ativa / operação local)

Índices obrigatórios (Fase 1):

| Índice | Tabela | Colunas | Objetivo |
|---|---|---|---|
| `idx_cidadao_lote_indicador` | `cidadao_registro_base` | (`lote_id`, `tipo_indicador`) | Filtrar registros por lote e indicador. |
| `idx_cidadao_microarea` | `cidadao_registro_base` | (`microarea`) | Busca ativa por microárea. |
| `idx_detalhe_gestacao_status` | `detalhe_gestacao_puerperio` | (`status_ciclo`) | Filtrar gestantes ativas/encerradas/alertas. |
| `idx_criterio_cidadao` | `avaliacao_criterio_indicador` | (`cidadao_registro_id`) | Carregar critérios de um cidadão rapidamente. |

Índices complementares (recomendados, baixo custo):
- `idx_criterio_cidadao_codigo` (`cidadao_registro_id`, `codigo_criterio`) para busca de prática específica.
- `idx_lote_equipe` (`equipe_ine`, `data_hora_importacao`) para histórico de importações por equipe.

---

## 7. DDL SQL — `V1__init_schema.sql`

```sql
-- ============================================================
-- V1__init_schema.sql
-- Sistema: e-SUS Helper PET
-- Banco:   SQLite (local)
-- Escopo:  Fase 1 - Gestação e Puerpério (ciclo gestacional)
--          + estrutura base extensível para os 7 indicadores APS
-- ============================================================

-- PRAGMAs (executar por conexão no bootstrap da aplicação Java/JDBC)
PRAGMA foreign_keys = ON;
PRAGMA journal_mode = WAL;
PRAGMA synchronous = NORMAL;
PRAGMA busy_timeout = 5000;
PRAGMA temp_store = MEMORY;

BEGIN TRANSACTION;

-- ------------------------------------------------------------
-- 1) Lote de importação (metadados do CSV)
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS importacao_lote (
    id                     INTEGER PRIMARY KEY AUTOINCREMENT,
    nome_arquivo_original  TEXT    NOT NULL,
    tipo_indicador         TEXT    NOT NULL,
    status_processamento   TEXT    NOT NULL,
    data_geracao_relatorio TEXT,
    unidade_saude          TEXT,
    equipe_nome            TEXT,
    equipe_ine             TEXT,
    tipo_equipe_aplicado   TEXT,
    usuario_gerador        TEXT,
    offset_detectado       INTEGER,
    data_hora_importacao   TEXT    NOT NULL,

    CONSTRAINT ck_lote_tipo_indicador CHECK (
        tipo_indicador IN (
            'GESTACAO_PUERPERIO',
            'DESENVOLVIMENTO_INFANTIL',
            'PESSOA_IDOSA',
            'DIABETES',
            'HIPERTENSAO',
            'SAUDE_DA_MULHER',
            'SAUDE_BUCAL'
        )
    ),
    CONSTRAINT ck_lote_status_processamento CHECK (
        status_processamento IN ('PROCESSADO', 'NAO_ATIVO_FASE_ATUAL', 'ERRO_LAYOUT')
    ),
    CONSTRAINT ck_lote_tipo_equipe CHECK (
        tipo_equipe_aplicado IS NULL OR tipo_equipe_aplicado IN ('eSF_70', 'eAP_76', 'NAO_INFORMADO')
    ),
    CONSTRAINT ck_lote_data_geracao_iso CHECK (
        data_geracao_relatorio IS NULL OR data_geracao_relatorio GLOB '????-??-??'
    ),
    CONSTRAINT ck_lote_data_hora_importacao_iso CHECK (
        data_hora_importacao GLOB '????-??-?? ??:??:??'
    )
);

-- ------------------------------------------------------------
-- 2) Registro base do cidadão (comum aos 7 indicadores)
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS cidadao_registro_base (
    id                      INTEGER PRIMARY KEY AUTOINCREMENT,
    lote_id                 INTEGER NOT NULL,
    tipo_indicador          TEXT    NOT NULL,
    nome_cidada             TEXT,
    cpf                     TEXT,
    cns                     TEXT,
    data_nascimento         TEXT,
    microarea               TEXT,
    pontuacao_obtida        INTEGER,
    pontuacao_maxima        INTEGER,
    percentual_atingido     REAL,
    classificacao_desempenho TEXT,
    rastreio_profissional_json TEXT,

    CONSTRAINT fk_cidadao_lote
        FOREIGN KEY (lote_id) REFERENCES importacao_lote(id)
        ON UPDATE CASCADE
        ON DELETE RESTRICT,

    CONSTRAINT ck_cidadao_tipo_indicador CHECK (
        tipo_indicador IN (
            'GESTACAO_PUERPERIO',
            'DESENVOLVIMENTO_INFANTIL',
            'PESSOA_IDOSA',
            'DIABETES',
            'HIPERTENSAO',
            'SAUDE_DA_MULHER',
            'SAUDE_BUCAL'
        )
    ),
    CONSTRAINT ck_cidadao_data_nascimento_iso CHECK (
        data_nascimento IS NULL OR data_nascimento GLOB '????-??-??'
    ),
    CONSTRAINT ck_cidadao_pontuacao_obtida CHECK (
        pontuacao_obtida IS NULL OR pontuacao_obtida >= 0
    ),
    CONSTRAINT ck_cidadao_pontuacao_maxima CHECK (
        pontuacao_maxima IS NULL OR pontuacao_maxima >= 0
    ),
    CONSTRAINT ck_cidadao_percentual CHECK (
        percentual_atingido IS NULL OR (percentual_atingido >= 0 AND percentual_atingido <= 100)
    ),
    CONSTRAINT ck_cidadao_classificacao CHECK (
        classificacao_desempenho IS NULL OR classificacao_desempenho IN (
            'OTIMO', 'BOM', 'SUFICIENTE', 'REGULAR'
        )
    )
);

-- ------------------------------------------------------------
-- 3) Detalhe específico: Gestação e Puerpério (Fase 1)
--    1:1 com cidadao_registro_base para tipo_indicador = GESTACAO_PUERPERIO
--    (demais indicadores terão suas tabelas de detalhe em migrações futuras)
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS detalhe_gestacao_puerperio (
    cidadao_registro_id INTEGER PRIMARY KEY,
    dum                 TEXT,
    dpp_dum             TEXT,
    dpp_eco             TEXT,
    ig_semanas          INTEGER,
    ig_dias             INTEGER,
    risco_gestacional   TEXT,
    status_ciclo        TEXT,

    CONSTRAINT fk_detalhe_gestacao_cidadao
        FOREIGN KEY (cidadao_registro_id) REFERENCES cidadao_registro_base(id)
        ON UPDATE CASCADE
        ON DELETE CASCADE,

    CONSTRAINT ck_gestacao_dum_iso CHECK (dum IS NULL OR dum GLOB '????-??-??'),
    CONSTRAINT ck_gestacao_dpp_dum_iso CHECK (dpp_dum IS NULL OR dpp_dum GLOB '????-??-??'),
    CONSTRAINT ck_gestacao_dpp_eco_iso CHECK (dpp_eco IS NULL OR dpp_eco GLOB '????-??-??'),
    CONSTRAINT ck_gestacao_ig_semanas CHECK (ig_semanas IS NULL OR ig_semanas >= 0),
    CONSTRAINT ck_gestacao_ig_dias CHECK (ig_dias IS NULL OR ig_dias >= 0),
    CONSTRAINT ck_gestacao_status_ciclo CHECK (
        status_ciclo IS NULL OR status_ciclo IN (
            'GESTANTE_ATIVA',
            'CICLO_ENCERRADO',
            'POSSIVEL_ABORTO_ABANDONO'
        )
    )
);

-- ------------------------------------------------------------
-- 4) Avaliação de critérios por indicador (genérica/extensível)
--    Ex.: Gestação usa códigos A..K; futuros indicadores usarão seus códigos.
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS avaliacao_criterio_indicador (
    id                  INTEGER PRIMARY KEY AUTOINCREMENT,
    cidadao_registro_id INTEGER NOT NULL,
    tipo_indicador      TEXT    NOT NULL,
    codigo_criterio     TEXT    NOT NULL,
    descricao_criterio  TEXT,
    status_avaliacao    TEXT    NOT NULL,
    pontos_obtidos      INTEGER NOT NULL DEFAULT 0,
    pontos_possiveis    INTEGER NOT NULL DEFAULT 0,
    evidencia_bruta_csv TEXT,
    justificativa_regra TEXT,

    CONSTRAINT fk_criterio_cidadao
        FOREIGN KEY (cidadao_registro_id) REFERENCES cidadao_registro_base(id)
        ON UPDATE CASCADE
        ON DELETE CASCADE,

    CONSTRAINT ck_criterio_tipo_indicador CHECK (
        tipo_indicador IN (
            'GESTACAO_PUERPERIO',
            'DESENVOLVIMENTO_INFANTIL',
            'PESSOA_IDOSA',
            'DIABETES',
            'HIPERTENSAO',
            'SAUDE_DA_MULHER',
            'SAUDE_BUCAL'
        )
    ),
    CONSTRAINT ck_criterio_status_avaliacao CHECK (
        status_avaliacao IN (
            'CONCLUIDO',
            'PENDENTE',
            'ATENCAO_REVISAR',
            'AGUARDANDO_JANELA',
            'NAO_SE_APLICA'
        )
    ),
    CONSTRAINT ck_criterio_pontos_obtidos CHECK (pontos_obtidos >= 0),
    CONSTRAINT ck_criterio_pontos_possiveis CHECK (pontos_possiveis >= 0),
    CONSTRAINT uq_criterio_por_cidadao UNIQUE (cidadao_registro_id, tipo_indicador, codigo_criterio)
);

-- ------------------------------------------------------------
-- 5) Log local de auditoria LGPD / privacidade operacional
--    (sem PII; sem FK para cidadão para evitar retenção de vínculo)
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS log_auditoria_lgpd (
    id                    INTEGER PRIMARY KEY AUTOINCREMENT,
    acao                  TEXT NOT NULL,
    data_hora             TEXT NOT NULL,
    detalhes_anonimizados TEXT,

    CONSTRAINT ck_lgpd_data_hora_iso CHECK (data_hora GLOB '????-??-?? ??:??:??')
);

-- ------------------------------------------------------------
-- Índices (Busca Ativa / consultas locais)
-- ------------------------------------------------------------
CREATE INDEX IF NOT EXISTS idx_cidadao_lote_indicador
    ON cidadao_registro_base (lote_id, tipo_indicador);

CREATE INDEX IF NOT EXISTS idx_cidadao_microarea
    ON cidadao_registro_base (microarea);

CREATE INDEX IF NOT EXISTS idx_detalhe_gestacao_status
    ON detalhe_gestacao_puerperio (status_ciclo);

CREATE INDEX IF NOT EXISTS idx_criterio_cidadao
    ON avaliacao_criterio_indicador (cidadao_registro_id);

-- Índices complementares recomendados
CREATE INDEX IF NOT EXISTS idx_criterio_cidadao_codigo
    ON avaliacao_criterio_indicador (cidadao_registro_id, codigo_criterio);

CREATE INDEX IF NOT EXISTS idx_lote_equipe_data
    ON importacao_lote (equipe_ine, data_hora_importacao);

CREATE INDEX IF NOT EXISTS idx_cidadao_lote_microarea
    ON cidadao_registro_base (lote_id, microarea);

COMMIT;
```

---

## 8. Regras de integridade e convenções

### 8.1 Convenções de dados

| Convenção | Regra |
|---|---|
| Datas | Formato canônico (armazenamento): `YYYY-MM-DD` (data) e `YYYY-MM-DD HH:MM:SS` (data/hora local). Entrada/saída em formato brasileiro (`DD/MM/AAAA`) devem ser convertidas nas camadas de ingestão/apresentação. |
| Booleanos | Não usados nesta versão; preferir status/texto de domínio quando houver mais de 2 estados. |
| CPF/CNS | `TEXT` para preservar zeros à esquerda e evitar perda de precisão. |
| JSON | Armazenado como `TEXT` (`rastreio_profissional_json`); validação/serialização na camada Java. |
| Enums | Controlados por `CHECK` no SQLite + enum Java correspondente. |

### 8.2 Integridade de negócio (camada Java/JDBC)

- Validar coerência `importacao_lote.tipo_indicador` x `cidadao_registro_base.tipo_indicador`.
- Criar `detalhe_gestacao_puerperio` somente quando `tipo_indicador = 'GESTACAO_PUERPERIO'`.
- Em Fase 1, lotes de indicadores não ativos devem ser registrados com `status_processamento = 'NAO_ATIVO_FASE_ATUAL'` (sem cálculo).
- `POSSIVEL_ABORTO_ABANDONO` pode coexistir como alerta de ciclo conforme regra de negócio (RF02); a aplicação deve definir precedência de exibição, mantendo rastreabilidade.
- `percentual_atingido` deve ser calculado pela fórmula do RF14 (`P_obtidos / P_max_aplicavel * 100`).
- Ao remover CSV temporário/exportação temporária, registrar evento em `log_auditoria_lgpd` (RNF04).

### 8.3 Estratégia de migração

- Migração inicial: `V1__init_schema.sql`.
- Migrações futuras por indicador (exemplos):
  - `V2__detalhe_desenvolvimento_infantil.sql`
  - `V3__detalhe_diabetes.sql`
- Alterações aditivas (novas colunas/tabelas/índices) devem ser versionadas; evitar reescrita destrutiva.

---

## 9. Mapeamento com requisitos

| Requisito | Suporte na modelagem |
|---|---|
| RF01 | `detalhe_gestacao_puerperio.dum/ig_dias/ig_semanas/status_ciclo` |
| RF02 | `importacao_lote.tipo_equipe_aplicado`, `detalhe_gestacao_puerperio.status_ciclo` |
| RF03-RF11 | `avaliacao_criterio_indicador` (um registro por critério A..K, com status/pontos/evidência) |
| RF12 | `cidadao_registro_base.rastreio_profissional_json` |
| RF13 | `avaliacao_criterio_indicador.evidencia_bruta_csv` + `justificativa_regra` |
| RF14 | `pontuacao_obtida`, `pontuacao_maxima`, `percentual_atingido`, `classificacao_desempenho` |
| RF15 | `tipo_indicador` com os 7 valores APS; base comum + detalhe específico por indicador |
| RF16 | `importacao_lote` (metadados, status, offset, data/hora) |
| RNF02 | `importacao_lote.offset_detectado` |
| RNF04 | SQLite local, sem PII no log LGPD, trilha de limpeza/exportação |

---

## 10. Observações para implementação Java 21 (JDBC)

- Ativar PRAGMAs em toda conexão (`foreign_keys`, `WAL`, `synchronous`, `busy_timeout`).
- Usar transação por lote de importação (inserção de lote + registros + critérios) para consistência.
- Preferir `PreparedStatement` e *batch insert* para leitura em stream do CSV.
- Mapear domínios para `enum` Java (`TipoIndicador`, `StatusProcessamento`, `StatusCicloGestacao`, `StatusAvaliacaoCriterio`, `ClassificacaoDesempenho`).
- Manter DTOs `record` na camada de apresentação, sem expor entidades JDBC diretamente (ver [[03-regras-arquitetura-testes]]).
