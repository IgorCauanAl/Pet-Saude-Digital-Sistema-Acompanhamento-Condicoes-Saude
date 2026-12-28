-- ============================================================
-- V2__preenchimento_manual.sql
-- Sistema: e-SUS Helper PET
-- Escopo:  Persistência do preenchimento manual por paciente
--          (identidade estável por CPF/CNS, independente do lote)
-- ============================================================

CREATE TABLE IF NOT EXISTS preenchimento_manual_paciente (
    chave_paciente           TEXT PRIMARY KEY,

    -- Snapshot dos dados automáticos para consulta dos registros salvos
    nome_cidada              TEXT,
    cpf_cns                  TEXT,
    data_nascimento          TEXT,
    telefone                 TEXT,
    microarea                TEXT,
    dum                      TEXT,
    dpp                      TEXT,
    ig_semanas               TEXT,
    status_ciclo             TEXT,
    risco_gestacional        TEXT,
    dtpa                     TEXT,
    sifilis1                 TEXT,
    hiv1                     TEXT,
    hep_b1                   TEXT,
    hep_c1                   TEXT,
    sifilis3                 TEXT,
    hiv3                     TEXT,
    classificacao            TEXT,
    percentual               TEXT,
    pendencias_automaticas   TEXT,

    -- Manual - Gestão
    acs_responsavel          TEXT,
    status_manual            TEXT,
    pendencias_manuais       TEXT,

    -- Manual - Consultas 1ª a 7ª (data, PA, peso, altura, profissional)
    c1_data                  TEXT,
    c1_pa                    TEXT,
    c1_peso                  TEXT,
    c1_altura                TEXT,
    c1_profissional          TEXT,
    c2_data                  TEXT,
    c2_pa                    TEXT,
    c2_peso                  TEXT,
    c2_altura                TEXT,
    c2_profissional          TEXT,
    c3_data                  TEXT,
    c3_pa                    TEXT,
    c3_peso                  TEXT,
    c3_altura                TEXT,
    c3_profissional          TEXT,
    c4_data                  TEXT,
    c4_pa                    TEXT,
    c4_peso                  TEXT,
    c4_altura                TEXT,
    c4_profissional          TEXT,
    c5_data                  TEXT,
    c5_pa                    TEXT,
    c5_peso                  TEXT,
    c5_altura                TEXT,
    c5_profissional          TEXT,
    c6_data                  TEXT,
    c6_pa                    TEXT,
    c6_peso                  TEXT,
    c6_altura                TEXT,
    c6_profissional          TEXT,
    c7_data                  TEXT,
    c7_pa                    TEXT,
    c7_peso                  TEXT,
    c7_altura                TEXT,
    c7_profissional          TEXT,

    -- Manual - Visitas domiciliares e Odonto
    visita1                  TEXT,
    visita2                  TEXT,
    visita3                  TEXT,
    odonto_data              TEXT,

    data_atualizacao         TEXT NOT NULL
);

CREATE INDEX IF NOT EXISTS idx_manual_nome
    ON preenchimento_manual_paciente (nome_cidada);

CREATE INDEX IF NOT EXISTS idx_manual_atualizacao
    ON preenchimento_manual_paciente (data_atualizacao);
