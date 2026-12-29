-- V3__overrides_manuais_criterios.sql
-- Campos manuais que podem complementar/corrigir evidências do CSV (Fase B).
-- Origem efetiva: quando preenchido, o valor manual prevalece no cálculo.

ALTER TABLE preenchimento_manual_paciente ADD COLUMN dum_manual TEXT;
ALTER TABLE preenchimento_manual_paciente ADD COLUMN dpp_manual TEXT;
ALTER TABLE preenchimento_manual_paciente ADD COLUMN dtpa_manual TEXT;
ALTER TABLE preenchimento_manual_paciente ADD COLUMN sifilis1_manual TEXT;
ALTER TABLE preenchimento_manual_paciente ADD COLUMN hiv1_manual TEXT;
ALTER TABLE preenchimento_manual_paciente ADD COLUMN hep_b1_manual TEXT;
ALTER TABLE preenchimento_manual_paciente ADD COLUMN hep_c1_manual TEXT;
ALTER TABLE preenchimento_manual_paciente ADD COLUMN sifilis3_manual TEXT;
ALTER TABLE preenchimento_manual_paciente ADD COLUMN hiv3_manual TEXT;
ALTER TABLE preenchimento_manual_paciente ADD COLUMN qtd_consultas_pre_natal_manual TEXT;
ALTER TABLE preenchimento_manual_paciente ADD COLUMN qtd_consultas_12sem_manual TEXT;
ALTER TABLE preenchimento_manual_paciente ADD COLUMN data_primeira_consulta_manual TEXT;
ALTER TABLE preenchimento_manual_paciente ADD COLUMN qtd_pa_manual TEXT;
ALTER TABLE preenchimento_manual_paciente ADD COLUMN qtd_peso_altura_manual TEXT;
ALTER TABLE preenchimento_manual_paciente ADD COLUMN qtd_visitas_acs_manual TEXT;
ALTER TABLE preenchimento_manual_paciente ADD COLUMN qtd_odonto_manual TEXT;
-- Fase C: rastreabilidade da origem efetiva (MANUAL / CSV / SEM EVIDÊNCIA) por campo.
ALTER TABLE preenchimento_manual_paciente ADD COLUMN rastreabilidade TEXT;
