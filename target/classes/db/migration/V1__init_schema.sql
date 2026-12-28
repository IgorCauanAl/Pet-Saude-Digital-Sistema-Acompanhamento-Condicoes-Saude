-- ============================================================
-- V1__init_schema.sql
-- Sistema: e-SUS Helper PET
-- Banco:   SQLite (local)
-- Escopo:  Fase 1 - Gestação e Puerpério (ciclo gestacional)
--          + estrutura base extensível para os 7 indicadores APS
-- ============================================================

PRAGMA foreign_keys = ON;
PRAGMA journal_mode = WAL;
PRAGMA synchronous = NORMAL;
PRAGMA busy_timeout = 5000;
PRAGMA temp_store = MEMORY;

BEGIN TRANSACTION;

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

CREATE TABLE IF NOT EXISTS log_auditoria_lgpd (
    id                    INTEGER PRIMARY KEY AUTOINCREMENT,
    acao                  TEXT NOT NULL,
    data_hora             TEXT NOT NULL,
    detalhes_anonimizados TEXT,

    CONSTRAINT ck_lgpd_data_hora_iso CHECK (data_hora GLOB '????-??-?? ??:??:??')
);

CREATE INDEX IF NOT EXISTS idx_cidadao_lote_indicador
    ON cidadao_registro_base (lote_id, tipo_indicador);

CREATE INDEX IF NOT EXISTS idx_cidadao_microarea
    ON cidadao_registro_base (microarea);

CREATE INDEX IF NOT EXISTS idx_detalhe_gestacao_status
    ON detalhe_gestacao_puerperio (status_ciclo);

CREATE INDEX IF NOT EXISTS idx_criterio_cidadao
    ON avaliacao_criterio_indicador (cidadao_registro_id);

CREATE INDEX IF NOT EXISTS idx_criterio_cidadao_codigo
    ON avaliacao_criterio_indicador (cidadao_registro_id, codigo_criterio);

CREATE INDEX IF NOT EXISTS idx_lote_equipe_data
    ON importacao_lote (equipe_ine, data_hora_importacao);

CREATE INDEX IF NOT EXISTS idx_cidadao_lote_microarea
    ON cidadao_registro_base (lote_id, microarea);

COMMIT;
