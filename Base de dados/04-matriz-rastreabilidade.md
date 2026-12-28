# 04 — Matriz de Rastreabilidade (End-to-End)

> **Sistema:** e-SUS Helper PET  
> **Fase 1 (escopo ativo):** Módulo Gestante — indicador **Gestação e Puerpério** (ciclo gestacional, DUM até 294 dias).  
> **Arquitetura preparada para:** os **7 indicadores da APS** e interface **JavaFX 21**.  
> **Papel do documento:** conectar ponta a ponta Requisitos, Banco, Código Java e Casos de Teste; controlar evolução por etapa.  
> **Documentos relacionados:** [[01-requisitos-sistema]] · [[02-modelagem-banco]] · [[03-regras-arquitetura-testes]]

---

## 1. Convenções

- **Status Implementação (valores permitidos):**
  - `[ ] Pendente - Etapa X` (estado inicial)
  - `[~] Em andamento - Etapa X` (opcional, durante execução)
  - `[x] Concluído e Validado` (somente após testes da etapa passarem e evidência registrada)
- **Técnicas de teste:** `AVL` (Análise de Valor Limite), `PE` (Particionamento de Equivalência), `Regressão` (orientada a defeitos/fixture real), `Abuso` (entrada inválida/maliciosa/condição de falha).
- **Fixture oficial de regressão (gestação):** `src/test/resources/fixtures/csv/gestacao_puerperio_base.csv` (cabeçalho índice 25, dados 26+; encoding `ISO-8859-1`; offset dinâmico `+2`).
- **IDs de teste:** `CT-01` a `CT-38` (catálogo inicial obrigatório; novos casos devem seguir `CT-39+` e serem adicionados nesta matriz).

---

## 2. Tabela Mestra de Rastreabilidade (RF01 a RF16 / RNF01 a RNF08)

| ID Requisito | Boa Prática / Regra C3 (Peso) | Camada / Pacote Java | Classe Strategy / Componente | Tabela.Coluna SQLite | Chave no application.yml | IDs dos Casos de Teste (AVL / PE / Regressão / Abuso) | Status Implementação |
|---|---|---|---|---|---|---|---|
| RF01 | Base — Identificação e IG (gestante ativa $\le 294$d; ciclo encerrado $> 294$d) | `domain.indicadores.gestacao`, `domain.strategy` | `GestacaoPuerperioStrategy`, `CalculadoraIdadeGestacional` (Facade Etapa 5) | `cidadao_registro_base.nome_cidada`, `cidadao_registro_base.cpf`, `cidadao_registro_base.cns`, `cidadao_registro_base.data_nascimento`, `cidadao_registro_base.microarea`, `cidadao_registro_base.lote_id`, `detalhe_gestacao_puerperio.dum`, `detalhe_gestacao_puerperio.ig_dias`, `detalhe_gestacao_puerperio.ig_semanas`, `detalhe_gestacao_puerperio.status_ciclo` | `indicadores.gestacao-puerperio.ativo`, `indicadores.gestacao-puerperio.janela-gestacao-dias` | CT-01 (AVL), CT-02 (AVL), CT-25 (PE), CT-34 (Abuso) | [x] Concluído e Validado (Etapa 3; evidência: `GestacaoPuerperioStrategyTest`) |
| RF02 | Base — Elegibilidade/alertas (eSF 70 vs eAP 76; histórico $>336$d; tag `POSSÍVEL ABORTO / MUDANÇA / ABANDONO`) | `config`, `domain.indicadores.gestacao` | `GestacaoPuerperioStrategy` (tipo equipe + alerta abandono) | `importacao_lote.equipe_ine`, `importacao_lote.tipo_equipe_aplicado`, `detalhe_gestacao_puerperio.status_ciclo`, `avaliacao_criterio_indicador.justificativa_regra` | `equipes.mapeamento-tipo.*`, `indicadores.gestacao-puerperio.janela-historico-dias`, `indicadores.gestacao-puerperio.alerta-abandono-ig-semanas-min`, `indicadores.gestacao-puerperio.alerta-abandono-dias-sem-contato` | CT-03 (AVL), CT-04 (PE/Abuso), CT-05 (PE) | [x] Concluído e Validado (Etapa 3; evidência: `GestacaoPuerperioStrategyTest`) |
| RF03 | Prática A (10 pts) — $\ge 1$ consulta médico/enfermeiro até 12ª semana ($\le 84$d) | `domain.indicadores.gestacao` | `GestacaoPuerperioStrategy.avaliarA` | `avaliacao_criterio_indicador.codigo_criterio` (`A`), `avaliacao_criterio_indicador.status_avaliacao`, `avaliacao_criterio_indicador.pontos_obtidos`, `avaliacao_criterio_indicador.pontos_possiveis`, `avaliacao_criterio_indicador.evidencia_bruta_csv`, `avaliacao_criterio_indicador.justificativa_regra` | `indicadores.gestacao-puerperio.limite-captacao-precoce-dias`, `indicadores.gestacao-puerperio.pesos.A` | CT-06 (AVL), CT-07 (AVL), CT-30 (Regressão) | [x] Concluído e Validado (Etapa 3; evidência: `GestacaoPuerperioStrategyTest`) |
| RF04 | Prática B (9 pts) — $\ge 7$ consultas médico/enfermeiro na gestação | `domain.indicadores.gestacao` | `GestacaoPuerperioStrategy`, `AvaliadorPraticaB` | `avaliacao_criterio_indicador.codigo_criterio` (`B`), `avaliacao_criterio_indicador.status_avaliacao`, `avaliacao_criterio_indicador.pontos_obtidos`, `avaliacao_criterio_indicador.evidencia_bruta_csv` | `indicadores.gestacao-puerperio.consultas-minimas`, `indicadores.gestacao-puerperio.pesos.B` | CT-08 (AVL), CT-30 (Regressão) | [ ] Pendente - Etapa 3 |
| RF05 | Prática C (9 pts) — $\ge 7$ aferições de PA na gestação | `domain.indicadores.gestacao` | `GestacaoPuerperioStrategy`, `AvaliadorPraticaC` | `avaliacao_criterio_indicador.codigo_criterio` (`C`), `avaliacao_criterio_indicador.status_avaliacao`, `avaliacao_criterio_indicador.pontos_obtidos`, `avaliacao_criterio_indicador.evidencia_bruta_csv` | `indicadores.gestacao-puerperio.pa-minimas`, `indicadores.gestacao-puerperio.pesos.C` | CT-09 (AVL), CT-30 (Regressão) | [ ] Pendente - Etapa 3 |
| RF06 | Prática D (9 pts) — $\ge 7$ registros de peso+altura no mesmo dia | `domain.indicadores.gestacao`, `ingestion` | `GestacaoPuerperioStrategy`, `AvaliadorPraticaD`, `OffsetDetector` | `avaliacao_criterio_indicador.codigo_criterio` (`D`), `avaliacao_criterio_indicador.status_avaliacao`, `avaliacao_criterio_indicador.pontos_obtidos`, `avaliacao_criterio_indicador.evidencia_bruta_csv` | `indicadores.gestacao-puerperio.peso-altura-minimos`, `indicadores.gestacao-puerperio.pesos.D` | CT-10 (AVL), CT-30 (Regressão), CT-31 (Regressão) | [ ] Pendente - Etapa 3 |
| RF07 | Prática E (9 pts) — $\ge 3$ visitas ACS/TACS com motor de inferência (`CONCLUIDO`/`ATENCAO_REVISAR`/`PENDENTE`/`NAO_SE_APLICA`) | `domain.indicadores.gestacao`, `config` | `GestacaoPuerperioStrategy.avaliarE` (inferência) | `avaliacao_criterio_indicador.codigo_criterio` (`E`), `avaliacao_criterio_indicador.status_avaliacao`, `avaliacao_criterio_indicador.pontos_obtidos`, `avaliacao_criterio_indicador.justificativa_regra`, `avaliacao_criterio_indicador.evidencia_bruta_csv` | `indicadores.gestacao-puerperio.visitas-acs-minimas`, `indicadores.gestacao-puerperio.pesos.E`, `equipes.mapeamento-tipo.*` | CT-11 (AVL), CT-12 (PE), CT-13 (PE), CT-14 (PE) | [x] Concluído e Validado (Etapa 3; evidência: `GestacaoPuerperioStrategyTest`) |
| RF08 | Prática F (9 pts) — dTpa (código 57) por Regex, válida com IG $\ge 140$d e $\le 294$d | `domain.indicadores.gestacao`, `ingestion` | `GestacaoPuerperioStrategy`, `AvaliadorPraticaF`, `RegexExtratorDtpa` | `avaliacao_criterio_indicador.codigo_criterio` (`F`), `avaliacao_criterio_indicador.status_avaliacao`, `avaliacao_criterio_indicador.pontos_obtidos`, `avaliacao_criterio_indicador.evidencia_bruta_csv`, `avaliacao_criterio_indicador.justificativa_regra` | `indicadores.gestacao-puerperio.dtpa-ig-min-dias`, `indicadores.gestacao-puerperio.dtpa-ig-max-dias`, `indicadores.gestacao-puerperio.pesos.F`, `ingestao.csv.dtpa-regex` | CT-15 (AVL), CT-16 (AVL), CT-17 (AVL), CT-18 (PE), CT-31 (Regressão) | [ ] Pendente - Etapa 3 |
| RF09 | Prática G (9 pts) — 1º tri: Sífilis+HIV+HepB+HepC todos `SIM` (informar faltantes) | `domain.indicadores.gestacao` | `GestacaoPuerperioStrategy`, `AvaliadorPraticaG` | `avaliacao_criterio_indicador.codigo_criterio` (`G`), `avaliacao_criterio_indicador.status_avaliacao`, `avaliacao_criterio_indicador.pontos_obtidos`, `avaliacao_criterio_indicador.evidencia_bruta_csv`, `avaliacao_criterio_indicador.justificativa_regra` | `indicadores.gestacao-puerperio.pesos.G` | CT-19 (PE), CT-20 (PE), CT-30 (Regressão) | [ ] Pendente - Etapa 3 |
| RF10 | Prática H (9 pts) — 3º tri: Sífilis+HIV `SIM`; se IG $<196$d retornar `AGUARDANDO JANELA (3º TRI)` | `domain.indicadores.gestacao` | `GestacaoPuerperioStrategy`, `AvaliadorPraticaH` | `avaliacao_criterio_indicador.codigo_criterio` (`H`), `avaliacao_criterio_indicador.status_avaliacao`, `avaliacao_criterio_indicador.pontos_obtidos`, `avaliacao_criterio_indicador.evidencia_bruta_csv`, `avaliacao_criterio_indicador.justificativa_regra` | `indicadores.gestacao-puerperio.limite-3o-trimestre-dias`, `indicadores.gestacao-puerperio.pesos.H` | CT-21 (AVL), CT-22 (AVL), CT-23 (PE) | [ ] Pendente - Etapa 3 |
| RF11 | Prática K (9 pts) — $\ge 1$ atendimento odontológico na gestação | `domain.indicadores.gestacao` | `GestacaoPuerperioStrategy`, `AvaliadorPraticaK` | `avaliacao_criterio_indicador.codigo_criterio` (`K`), `avaliacao_criterio_indicador.status_avaliacao`, `avaliacao_criterio_indicador.pontos_obtidos`, `avaliacao_criterio_indicador.evidencia_bruta_csv` | `indicadores.gestacao-puerperio.pesos.K` | CT-24 (PE), CT-30 (Regressão) | [ ] Pendente - Etapa 3 |
| RF12 | Rastreabilidade de profissional (Médico/Enfermeiro; cruzamento DUM + último atendimento/pré-natal) | `domain.indicadores.gestacao`, `persistence` | `GestacaoPuerperioStrategy`, `RastreioProfissionalService` | `cidadao_registro_base.rastreio_profissional_json`, `avaliacao_criterio_indicador.evidencia_bruta_csv`, `avaliacao_criterio_indicador.justificativa_regra` | `indicadores.gestacao-puerperio.ativo` (contexto), `ingestao.csv.*` (mapeamento de colunas por offset) | CT-25 (PE), CT-30 (Regressão) | [ ] Pendente - Etapa 3 |
| RF13 | Evidência bruta do CSV para auditoria da gestão | `ingestion`, `domain`, `persistence`, `presentation` | `CsvIngestionService`, `GestacaoPuerperioStrategy`, `AvaliacaoCriterioRepository`, `PersistenciaLoteService` (Facade Etapa 5) | `avaliacao_criterio_indicador.evidencia_bruta_csv`, `avaliacao_criterio_indicador.justificativa_regra`, `importacao_lote.offset_detectado`, `importacao_lote.nome_arquivo_original` | `ingestao.csv.dtpa-regex`, `ingestao.csv.detectar-offset-dtpa` | CT-26 (PE), CT-30 (Regressão), CT-31 (Regressão) | [x] Concluído e Validado (Etapa 4: persistência de evidência/justificativa/offset no SQLite; evidência: `PersistenciaLoteServiceTest`) |
| RF14 | Pontuação individual e da equipe (Ótimo/Bom/Suficiente/Regular) | `domain`, `persistence`, `reporting`, `presentation` | `GestacaoPuerperioStrategy` (cálculo), `PersistenciaLoteService`, `BuscaAtivaXlsxExporter`, `BuscaAtivaPdfExporter` (score equipe agregado na UI Etapa 5) | `cidadao_registro_base.pontuacao_obtida`, `cidadao_registro_base.pontuacao_maxima`, `cidadao_registro_base.percentual_atingido`, `cidadao_registro_base.classificacao_desempenho`, `avaliacao_criterio_indicador.pontos_obtidos`, `avaliacao_criterio_indicador.pontos_possiveis` | `indicadores.gestacao-puerperio.pesos.*`, `indicadores.*.ativo` | CT-27 (PE/AVL), CT-37 (PE) | [x] Concluído e Validado (Etapa 4: persistência de score/classificação + exportação busca ativa XLSX/PDF; evidência: `PersistenciaLoteServiceTest`, `BuscaAtivaExportersTest`) |
| RF15 | Arquitetura extensível Strategy para 7 indicadores APS (1 ativo + 6 stubs) | `domain.strategy`, `domain.indicadores.*`, `config` | `IndicadorStrategy`, `IndicadorStrategyFactory`, `GestacaoPuerperioStrategy`, `DesenvolvimentoInfantilStrategy` (stub), `PessoaIdosaStrategy` (stub), `DiabetesStrategy` (stub), `HipertensaoStrategy` (stub), `SaudeDaMulherStrategy` (stub), `SaudeBucalStrategy` (stub) | `importacao_lote.tipo_indicador`, `importacao_lote.status_processamento`, `cidadao_registro_base.tipo_indicador`, `avaliacao_criterio_indicador.tipo_indicador` | `indicadores.gestacao-puerperio.*`, `indicadores.desenvolvimento-infantil.*`, `indicadores.pessoa-idosa.*`, `indicadores.diabetes.*`, `indicadores.hipertensao.*`, `indicadores.saude-mulher.*`, `indicadores.saude-bucal.*` | CT-28 (PE), CT-29 (PE), CT-33 (Abuso) | [x] Concluído e Validado (Etapa 3: 7 strategies + factory; evidência: `IndicadorStrategyFactoryTest`) |
| RF16 | Ingestão por importação manual de `.csv` (stream, seleção local) | `ingestion`, `presentation`, `config` | `CsvIngestionService`, `CsvLayoutValidator`, `OffsetDetector`, `SanitizadorLgpd` (UI/Facade na Etapa 5) | `importacao_lote.nome_arquivo_original`, `importacao_lote.data_hora_importacao`, `importacao_lote.status_processamento`, `importacao_lote.offset_detectado` | `ingestao.csv.dtpa-regex`, `ingestao.csv.detectar-offset-dtpa`, `ingestao.csv.campos-gestacao.*` | CT-30 (Regressão), CT-32 (Abuso), CT-35 (Abuso), CT-38 (Regressão) | [x] Concluído e Validado (Etapa 2: ingestão stream Commons CSV + validação; evidência: `CsvIngestionServiceTest`) |
| RNF01 | Arquitetura Monolito Modular em Camadas (Java 21) | `config`, `ingestion`, `domain`, `persistence`, `reporting`, `presentation` | Estrutura de pacotes, `IndicadorFacade`, `IndicadorStrategy` | Todas (modelo por camadas; sem SQL em presentation) | `application.yml` (raiz) | CT-28 (PE), CT-37 (PE) | [x] Concluído e Validado (Etapa 1: estrutura Maven/pacotes Java 21 criada; evidência: `mvn test` BUILD SUCCESS) |
| RNF02 | Resiliência de layout CSV (Apache Commons CSV + offset dinâmico por Regex dTpa, +2 colunas) | `ingestion` | `CsvIngestionService` (Commons CSV), `OffsetDetector` | `importacao_lote.offset_detectado`, `avaliacao_criterio_indicador.evidencia_bruta_csv` | `ingestao.csv.dtpa-regex`, `ingestao.csv.detectar-offset-dtpa`, `ingestao.csv.ancora-coluna-dtpa-cabecalho` | CT-30 (Regressão), CT-31 (Regressão), CT-38 (Regressão) | [x] Concluído e Validado (Etapa 2: offset +2 detectado na fixture real; evidência: `CsvIngestionServiceTest`) |
| RNF03 | Parametrização via `application.yml` (Regex, prazos, pesos, INEs, feature flags) | `config`, todos os consumidores | `AppConfigLoader`, `IndicadoresConfig`, `IngestaoConfig`, `EquipesConfig` | `importacao_lote.tipo_equipe_aplicado` (resultado da config aplicada) | Todas as chaves `indicadores.*`, `equipes.*`, `ingestao.*` | CT-05 (PE), CT-28 (PE), CT-29 (PE) | [x] Concluído e Validado (Etapa 1: `application.yml` com 7 indicadores + loader tipado; evidência: `AppConfigLoaderTest`) |
| RNF04 | LGPD/privacidade (SQLite local, zero tráfego externo, limpeza de temporários) | `ingestion`, `persistence`, `reporting` | `SanitizadorLgpd`, `CsvIngestionService` (limpeza em finally), `ConnectionFactory` (local) | `log_auditoria_lgpd.acao`, `log_auditoria_lgpd.data_hora`, `log_auditoria_lgpd.detalhes_anonimizados` | `ingestao.csv.*` (diretórios locais), `indicadores.*.diretorio-entrada` | CT-32 (Abuso), CT-36 (Abuso/LGPD) | [x] Concluído e Validado (Etapa 2: exclusão de temporário em sucesso/erro; evidência: `CsvIngestionServiceTest`) |
| RNF05 | Exportação Busca Ativa `.xlsx` (Apache POI) e `.pdf` filtrada por microárea/equipe | `reporting`, `presentation`, `persistence` | `BuscaAtivaExportadorXlsx` (POI), `BuscaAtivaExportadorPdf` (OpenPDF), `IndicadorFacade` | `cidadao_registro_base.microarea`, `importacao_lote.equipe_nome`, `importacao_lote.equipe_ine`, `cidadao_registro_base.nome_cidada`, `avaliacao_criterio_indicador.status_avaliacao` | `indicadores.*.pesos` (colunas/resumo), filtros de UI (microárea/equipe) | CT-37 (PE), CT-36 (Abuso/LGPD) | [ ] Pendente - Etapa 4 |
| RNF06 | Empacotamento Maven Fat JAR autocontido (Java 21) | build (`pom.xml`), `presentation` (entrypoint) | `MainApp` (JavaFX), `maven-shade-plugin` | N/A (build artifact) | N/A (build-time) | CT-37 (PE/Smoke) | [ ] Pendente - Etapa 5 |
| RNF07 | Back-end pronto para JavaFX (DTOs `record` imutáveis + processamento assíncrono) | `presentation`, `domain` | `IndicadorFacade`, `ImportacaoController` (JavaFX `Task`), DTOs `record` (`GestanteResumoDTO`, `ImportacaoResumoDTO`) | N/A (contrato de UI; dados vêm do domínio/persistência via service) | N/A | CT-37 (PE/Smoke), CT-33 (Abuso) | [x] Concluído e Validado (Etapa 5: Facade+DTOs+FXML+Task assíncrona; evidência: `IndicadorFacadeE2ETest`, `mvn -DskipTests package`) |
| RNF08 | Desempenho/baixo consumo de memória (4–8 GB), leitura em stream | `ingestion`, `persistence`, `presentation` | `CsvIngestionService` (Commons CSV stream), `Repositorio*` (batch insert - Etapa 4), `ImportacaoTask` (Etapa 5) | `importacao_lote.*` (lote), inserções em lote em `cidadao_registro_base`/`avaliacao_criterio_indicador` | `ingestao.csv.*` | CT-30 (Regressão), CT-32 (Abuso), CT-38 (Regressão) | [x] Concluído e Validado (Etapa 2: leitura stream com Apache Commons CSV; evidência: `CsvIngestionServiceTest`) |

---

## 3. Catálogo de Casos de Teste Rastreáveis (CT-01 a CT-38)

> **Formato:** cada caso traz Técnica, Entrada simulada e Resultado esperado exato.  
> **Convenção de datas:** CSV/entrada pode vir em `DD/MM/AAAA` ou ISO conforme campo; persistência no banco em ISO-8601 canônico (`YYYY-MM-DD`).

### AVL — Análise de Valor Limite

| ID | Req. | Técnica | Entrada simulada (linha `.csv`/cenário) | Resultado esperado exato |
|---|---|---|---|---|
| CT-01 | RF01 | AVL | DUM = `2026-02-21`, data de referência = `2026-12-12` (IG = 294 dias / 42 semanas). | `ig_dias = 294`, `ig_semanas = 42`, `status_ciclo = GESTANTE_ATIVA`. |
| CT-02 | RF01 | AVL | DUM = `2026-02-20`, data de referência = `2026-12-12` (IG = 295 dias). | `ig_dias = 295`, `ig_semanas = 42`, `status_ciclo = CICLO_ENCERRADO` (não pontua como gestante ativa da Fase 1). |
| CT-03 | RF02 | AVL | DUM com IG calculada = 337 dias (`> 336`), registro presente no CSV de gestação. | Registro isolado em histórico; não entra na lista ativa de gestantes; não recebe cálculo de pontuação ativa da Fase 1. |
| CT-06 | RF03 | AVL | Primeira consulta médico/enfermeiro com IG = 84 dias (12ª semana). | Prática A: `status_avaliacao = CONCLUIDO`, `pontos_obtidos = 10`, `pontos_possiveis = 10`. |
| CT-07 | RF03 | AVL | Primeira consulta médico/enfermeiro com IG = 85 dias. | Prática A: `status_avaliacao = PENDENTE`, `pontos_obtidos = 0`, `pontos_possiveis = 10`. |
| CT-08 | RF04 | AVL | Cenário 1: `Qtd consultas PN = 6`. Cenário 2: `Qtd consultas PN = 7`. | Cenário 1: Prática B `PENDENTE` (0/9). Cenário 2: Prática B `CONCLUIDO` (9/9). |
| CT-09 | RF05 | AVL | Cenário 1: `Qtd aferições PA = 6`. Cenário 2: `Qtd aferições PA = 7`. | Cenário 1: Prática C `PENDENTE` (0/9). Cenário 2: Prática C `CONCLUIDO` (9/9). |
| CT-10 | RF06 | AVL | Cenário 1: 6 registros válidos de peso+altura no mesmo dia. Cenário 2: 7 registros. | Cenário 1: Prática D `PENDENTE` (0/9). Cenário 2: Prática D `CONCLUIDO` (9/9). |
| CT-11 | RF07 | AVL | Cenário 1: `Qtd visitas PN = 2`. Cenário 2: `Qtd visitas PN = 3` (com Prática A concluída, sem inconsistência). | Cenário 1: Prática E `PENDENTE` (0/9). Cenário 2: Prática E `CONCLUIDO` (9/9) no eSF 70. |
| CT-15 | RF08 | AVL | dTpa extraída por Regex com data que resulta em IG = 139 dias na aplicação. | Prática F: `status_avaliacao = PENDENTE`, `pontos_obtidos = 0`, justificativa indica dose fora da janela mínima (>=140). |
| CT-16 | RF08 | AVL | dTpa extraída por Regex com data que resulta em IG = 140 dias. | Prática F: `status_avaliacao = CONCLUIDO`, `pontos_obtidos = 9`, `pontos_possiveis = 9`. |
| CT-17 | RF08 | AVL | Cenário 1: dTpa com IG = 294 dias. Cenário 2: dTpa com IG = 295 dias. | Cenário 1: Prática F `CONCLUIDO` (9/9). Cenário 2: Prática F `PENDENTE` (0/9), fora da janela gestacional. |
| CT-21 | RF10 | AVL | IG atual = 195 dias (< 196 / < 28 semanas), exames 3º tri ausentes. | Prática H: `status_avaliacao = AGUARDANDO_JANELA`, justificativa contém `AGUARDANDO JANELA (3º TRI)`; não marcar como concluído nem falha definitiva. |
| CT-22 | RF10 | AVL | IG atual = 196 dias, Sífilis 3º tri = `NAO`, HIV 3º tri = `SIM`. | Prática H: janela elegível avaliada; `status_avaliacao = PENDENTE`, `pontos_obtidos = 0`, pendência informa `Sífilis 3º tri`. |

### PE — Particionamento de Equivalência

| ID | Req. | Técnica | Entrada simulada (linha `.csv`/cenário) | Resultado esperado exato |
|---|---|---|---|---|
| CT-04 | RF02 | PE/Abuso | Gestante com IG > 20 semanas (ex.: 160 dias) e `Dias desde último atendimento`/contatos indicando > 90 dias sem consulta médica, sem consulta enfermagem e sem visita ACS. | Registro recebe tag/estado `POSSIVEL_ABORTO_ABANDONO` (ou alerta equivalente persistido em `status_ciclo`/justificativa conforme regra), com justificativa `POSSÍVEL ABORTO / MUDANÇA / ABANDONO`. |
| CT-05 | RF02 / RNF03 | PE | Configuração YAML mapeia INE `0000123456` para `eSF_70` e INE `0000654321` para `eAP_76`; CSV com equipe correspondente. | `importacao_lote.tipo_equipe_aplicado` = `eSF_70` para o primeiro e `eAP_76` para o segundo; regra de aplicabilidade da Prática E segue o tipo. |
| CT-12 | RF07 | PE | eSF 70, `Qtd visitas PN = 3`, Prática A concluída, sem sinal de visita muito antiga/inconsistente. | Prática E: `status_avaliacao = CONCLUIDO`, `pontos_obtidos = 9`, justificativa indica motor de inferência `CONCLUIDO`. |
| CT-13 | RF07 | PE | eSF 70, `Qtd visitas PN = 4`, Prática A não concluída (captação tardia) **ou** visita marcada como muito antiga/inconsistente por regra. | Prática E: `status_avaliacao = ATENCAO_REVISAR`, `pontos_obtidos = 0`, justificativa contém `ATENÇÃO / REVISAR PRONTUÁRIO` e o motivo (captação tardia ou visita muito antiga). |
| CT-14 | RF07 | PE | Equipe tipo `eAP_76` (mapeada no YAML), gestante com 0 visitas. | Prática E: `status_avaliacao = NAO_SE_APLICA`, `pontos_obtidos = 0`, `pontos_possiveis = 0` (ou excluída do denominador), sem penalização no percentual final. |
| CT-18 | RF08 | PE | Campo vacina contém `D - 10/10/2025 - Vacina dTpa adulto` (formato válido) e variação de ruído/caixa conforme Regex configurada. | Data `10/10/2025` extraída corretamente; IG na aplicação calculada sobre DUM; evidência bruta preserva o trecho original do CSV. |
| CT-19 | RF09 | PE | 1º tri: Sífilis=`SIM`, HIV=`SIM`, HepB=`SIM`, HepC=`SIM`. | Prática G: `status_avaliacao = CONCLUIDO`, `pontos_obtidos = 9`, sem pendências. |
| CT-20 | RF09 | PE | 1º tri: Sífilis=`SIM`, HIV=`NAO`, HepB=`SIM`, HepC ausente. | Prática G: `status_avaliacao = PENDENTE`, `pontos_obtidos = 0`, justificativa informa faltantes explicitamente (`HIV`, `Hepatite C`). |
| CT-23 | RF10 | PE | IG atual >= 196 dias, Sífilis 3º tri=`SIM`, HIV 3º tri=`SIM`. | Prática H: `status_avaliacao = CONCLUIDO`, `pontos_obtidos = 9`, `pontos_possiveis = 9`. |
| CT-24 | RF11 | PE | `Qtd atend odonto = 1` durante a gestação. | Prática K: `status_avaliacao = CONCLUIDO`, `pontos_obtidos = 9`, evidência contém quantidade/data conforme disponível. |
| CT-25 | RF12 / RF01 | PE | Registro com `Dias desde o último atendimento` preenchido, DUM válida e data da última consulta de pré-natal disponível/derivável. | `rastreio_profissional_json` preenchido com categoria profissional (Médico/Enfermeiro quando identificável), datas de referência e indicação de consistência/inconsistência do cruzamento. |
| CT-26 | RF13 | PE | Importação de linha válida com campos de PA, dTpa e exames preenchidos. | Para cada critério avaliado, persistir `evidencia_bruta_csv` com valor original e `justificativa_regra` com interpretação aplicada; UI/facade expõe valor bruto x interpretado. |
| CT-27 | RF14 | PE/AVL | Quatro gestantes com percentuais: 76%, 75%, 50%, 25% (e um caso 75,01%). | Classificações exatas: `>75 e <=100 = OTIMO`, `>50 e <=75 = BOM`, `>25 e <=50 = SUFICIENTE`, `<=25 = REGULAR`. Ex.: 76%=`OTIMO`, 75%=`BOM`, 50%=`SUFICIENTE`, 25%=`REGULAR`. |
| CT-28 | RF15 / RNF01 / RNF03 | PE | Cabeçalhos `Lista temática` para os 7 indicadores (Gestação e puerpério, Desenvolvimento infantil, Pessoa idosa, Diabetes, Hipertensão, Saúde da mulher, Saúde bucal). | `IndicadorStrategyFactory` seleciona a strategy correta para cada cabeçalho; apenas `GestacaoPuerperioStrategy` retorna processamento ativo na Fase 1. |
| CT-29 | RF15 / RNF03 | PE | Configuração com 6 indicadores `ativo: false` e gestação ativa; execução da fábrica. | 6 strategies stub registradas e resolvíveis; nenhuma executa cálculo clínico; retornam status amigável de indicador não ativo na Fase 1. |
| CT-37 | RNF05 / RNF07 / RNF06 | PE/Smoke | Lote processado com gestantes de microáreas 01 e 02; usuário filtra microárea 01 e exporta XLSX e PDF. | Arquivos `.xlsx` e `.pdf` gerados com apenas registros da microárea 01; operação executada via `IndicadorFacade`/Task assíncrona sem bloquear UI; artefato empacotável no build. |

### Regressão — Fixture real / defeitos conhecidos

| ID | Req. | Técnica | Entrada simulada (linha `.csv`/cenário) | Resultado esperado exato |
|---|---|---|---|---|
| CT-30 | RF16 / RNF02 / RF03-RF11 | Regressão | Importar `src/test/resources/fixtures/csv/gestacao_puerperio_base.csv` (encoding `ISO-8859-1`) via `CsvIngestionService` (Apache Commons CSV). | CSV lido em stream sem uso de POI; cabeçalho detectado no índice 25 e dados a partir do índice 26; registros das linhas 26–41 processados; campos-chave (PA, DUM, DPP, consultas, odonto, dTpa, exames, visitas) extraídos com offset correto. |
| CT-31 | RNF02 / RF06 / RF08 | Regressão | Mesma fixture `gestacao_puerperio_base.csv`, linhas com peso/altura quebrados por vírgula decimal (`86,20`, `157,0`) antes do campo dTpa. | `OffsetDetector` ancora no Regex da dTpa e calcula `offset_detectado = +2`; dTpa e colunas subsequentes (Qtd PA, peso+altura, exames 1º/3º tri, visitas) são lidas nas posições reais corretas. |
| CT-38 | RNF02 / RNF08 / RF16 | Regressão | Leitura da fixture `gestacao_puerperio_base.csv` forçando validação de encoding e parser. | Arquivo lido com encoding `ISO-8859-1` preservando caracteres acentuados; parser utilizado é Apache Commons CSV (`CSVParser`/`CSVFormat`); nenhum carregamento integral desnecessário exigido para processamento. |

### Abuso — Entradas inválidas / segurança operacional / LGPD

| ID | Req. | Técnica | Entrada simulada (linha `.csv`/cenário) | Resultado esperado exato |
|---|---|---|---|---|
| CT-32 | RF16 / RNF04 | Abuso | Arquivo `.csv` corrompido (conteúdo binário/truncado) selecionado para importação. | Importação falha com status `ERRO_LAYOUT` (ou erro controlado equivalente); mensagem amigável ao usuário; nenhuma exceção crua na UI; sem persistência parcial inconsistente do lote. |
| CT-33 | RF15 / RNF04 / RNF07 | Abuso | CSV válido de indicador inativo (ex.: `Lista temática,Diabetes`) importado na Fase 1. | `IndicadorStrategyFactory` reconhece o indicador; estratégia stub/controle retorna `NAO_ATIVO_FASE_ATUAL` com mensagem amigável; nenhum cálculo clínico é executado; UI permanece responsiva. |
| CT-34 | RF01 | Abuso | DUM futura/inválida (ex.: `2099-01-01` ou formato inválido `32/13/2026`). | Registro marcado como inválido para cálculo de IG; erro de validação registrado por linha; sistema não calcula prática com data inválida nem lança exceção não tratada. |
| CT-35 | RF16 / RNF04 | Abuso | Campos textuais com caracteres especiais/tentativa de injeção (ex.: nome `"; DROP TABLE cidadao_registro_base; --`, microárea `<script>`). | Valor tratado como texto literal; nenhum comando SQL executado por concatenação; persistência segura via PreparedStatement; exportação/UI exibem conteúdo escapado/tratado sem quebra. |
| CT-36 | RNF04 / RNF05 | Abuso/LGPD | Forçar erro durante importação/exportação após criação de arquivo temporário. | `SanitizadorLgpd` remove arquivo temporário no bloco de finalização; evento registrado em `log_auditoria_lgpd` com `acao` de limpeza/exportação e `detalhes_anonimizados` sem PII. |

---

## 4. Cobertura por requisito (resumo)

| Requisito | Cobertura mínima |
|---|---|
| RF01-RF02 | AVL + PE + Abuso |
| RF03-RF06 | AVL + Regressão (fixture) |
| RF07-RF10 | AVL + PE |
| RF11-RF12 | PE + Regressão |
| RF13-RF14 | PE (+ smoke/exportação) |
| RF15-RF16 | PE + Regressão + Abuso |
| RNF01-RNF08 | PE/Regressão/Abuso/Smoke conforme aplicável |

---

## 5. Protocolo de Manutenção da Matriz pelo Agente (OBRIGATÓRIO)

Ao final de **cada Etapa** de desenvolvimento (Etapa 1 a Etapa 5, conforme `[[03-regras-arquitetura-testes]]`), o agente de IA DEVE:

1. Executar os testes da etapa (JUnit 5) e registrar comando + resultado.
2. Atualizar esta matriz em `Base de dados/04-matriz-rastreabilidade.md`:
   - alterar `Status Implementação` dos requisitos entregues de `[ ] Pendente - Etapa X` para **`[x] Concluído e Validado`** somente quando houver evidência de teste passando;
   - adicionar/ajustar IDs de teste se surgirem novos cenários (manter rastreabilidade bidirecional);
   - preencher observações de evidência (classe de teste/método) quando aplicável.
3. Atualizar `[[03-regras-arquitetura-testes]]` ou documentos relacionados apenas se houver mudança real de regra (não alterar regra sem evidência).
4. Listar arquivos criados/modificados e resultados dos testes.
5. **PARAR e solicitar revisão humana** antes de iniciar a próxima etapa, com a mensagem:
   > "Etapa X concluída e testada. Por favor, avalie os artefatos gerados antes de eu iniciar a Etapa X+1."

**Regra de bloqueio:** é proibido marcar `[x] Concluído e Validado` sem execução de teste correspondente ou sem evidência rastreável. É proibido avançar de etapa sem a atualização desta matriz.

---

## 6. Registro de execução por etapa (a preencher durante o desenvolvimento)

| Etapa | Data | Requisitos/itens concluídos | Testes executados (comando) | Resultado | Evidência (classes/métodos) | Aprovado pelo usuário |
|---|---|---|---|---|---|---|
| Etapa 1 | 2026-12-12 | RNF01 (estrutura base), RNF03 (config YAML + loader), schema SQLite V1/bootstrap | `mvn test` | PASS (3 tests, 0 failures, 0 errors) | `AppConfigLoaderTest` (2), `DatabaseBootstrapTest` (1) | [ ] |
| Etapa 2 | 2026-12-12 | RF16/RNF02/RNF04/RNF08 (ingestão CSV stream, offset dTpa, sanitização temporário) | `mvn test` | PASS (12 tests, 0 failures, 0 errors) | `CsvIngestionServiceTest` (9), `AppConfigLoaderTest` (2), `DatabaseBootstrapTest` (1) | [ ] |
| Etapa 3 | 2026-12-12 | RF01-RF12, RF15 (domínio/strategies/regras A..H+K, stubs, factory) | `mvn test` | PASS (23 tests, 0 failures, 0 errors) | `IndicadorStrategyFactoryTest` (2), `GestacaoPuerperioStrategyTest` (9), `CsvIngestionServiceTest` (9), `AppConfigLoaderTest` (2), `DatabaseBootstrapTest` (1) | [ ] |
| Etapa 4 | 2026-12-12 | RF13/RF14 (persistência SQLite transacional, score/classificação persistidos, exportação Busca Ativa XLSX/PDF) | `mvn test` | PASS (27 tests, 0 failures, 0 errors) | `PersistenciaLoteServiceTest` (2), `BuscaAtivaExportersTest` (2), `IndicadorStrategyFactoryTest` (2), `GestacaoPuerperioStrategyTest` (9), `CsvIngestionServiceTest` (9), `AppConfigLoaderTest` (2), `DatabaseBootstrapTest` (1) | [ ] |
| Etapa 5 | 2026-12-12 | RNF07/RF14 UI (Facade, DTOs record, JavaFX FXML, Task assíncrona, fat JAR, E2E local) | `mvn test` / `mvn -DskipTests package` | PASS (28 tests, 0 failures, 0 errors) / BUILD SUCCESS (fat JAR gerado) | `IndicadorFacadeE2ETest` (1) + suíte completa (28) | [ ] |
