# 03 — Regras de Arquitetura e Testes (Constituição Operacional / Guardrail)

> **Sistema:** e-SUS Helper PET  
> **Fase 1 (escopo ativo):** indicador **Gestação e Puerpério** — foco exclusivo no **ciclo gestacional** (DUM até 294 dias).  
> **Arquitetura preparada para:** os **7 indicadores da APS** (6 em stub na Fase 1) e interface **JavaFX 21**.  
> **Papel do documento:** guardrail obrigatório para desenvolvimento, revisão e validação por agente de IA/humano.  
> **Documentos relacionados:** [[01-requisitos-sistema]] · [[02-modelagem-banco]] · [[04-matriz-rastreabilidade]]

---

## 0. Regra de ouro (execução disciplinada)

- Implementar **somente** o que pertence à etapa atual.
- Ao concluir cada etapa: executar testes, atualizar `[[04-matriz-rastreabilidade]]`, listar arquivos/resultados e **PARAR** para aprovação humana.
- Em caso de conflito entre código e documentação, prevalece: `[[01-requisitos-sistema]]` + este documento + `[[02-modelagem-banco]]`.

---

## 1. EXCEÇÕES E PROIBIÇÕES ESTRITAS (O QUE O AGENTE NÃO PODE FAZER)

| # | Proibição | Regra obrigatória |
|---|---|---|
| P01 | **NÃO** ativar regras do ciclo de Puerpério (Práticas **I** e **J**) na Fase 1. | Manter bloqueadas sob feature flag: `indicadores.gestacao-puerperio.modulo-puerperio-ativo: false`. |
| P02 | **NÃO** ativar os outros 6 indicadores na Fase 1. | Implementar apenas classes *Stub* registradas na fábrica para reconhecimento de layout e aviso amigável ao usuário. |
| P03 | **NÃO** usar Apache POI para ler arquivos `.csv` de entrada. | Leitura de `.csv` com **Apache Commons CSV** (`CSVParser` / `CSVFormat` em *stream*). **Apache POI** (`XSSFWorkbook`) é para exportação `.xlsx` (e eventual leitura `.xlsx` se necessário). |
| P04 | **NÃO** mapear colunas do `.csv` do PEC por índice fixo após a coluna 28 (`Meses desde o último atendimento`). | Usar **detecção dinâmica de offset** ancorada via Regex (`dTpa`). O exportador do PEC pode quebrar peso/altura decimais por vírgula (`86,20` e `157,0`), deslocando colunas seguintes em `+2` posições. |
| P05 | **NÃO** hardcodar Regex, prazos em dias, pesos ou INEs dentro de classes Java. | Tudo deve ser carregado do `application.yml` (config tipada). |
| P06 | **NÃO** acoplar regras de negócio, SQL ou parsing dentro de Controllers JavaFX. | JavaFX comunica-se exclusivamente via `IndicadorFacade` / `IndicadorStrategy` e DTOs `record` imutáveis. |
| P07 | **NÃO** realizar tráfego de rede externo ou manter arquivos `.csv` temporários em disco após persistência no SQLite. | Violação LGPD (RNF04): operação local-only e limpeza automática de temporários. |
| P08 | **NÃO** avançar para a próxima etapa sem checkpoint humano. | Antes de avançar: rodar testes da etapa atual, atualizar `[[04-matriz-rastreabilidade]]` e **PARAR solicitando aprovação humana**. |

**Consequência de violação:** a entrega da etapa é considerada inválida; corrigir antes de prosseguir.

---

## 2. STACK TECNOLÓGICA E ARQUITETURA (MONOLITO MODULAR EM CAMADAS)

### 2.1 Stack obrigatória

| Camada/uso | Tecnologia | Observação |
|---|---|---|
| Runtime & Linguagem | **Java 21 (LTS)** | Usar `records`, Pattern Matching, `switch` expressions, `var` quando melhorar clareza. |
| Interface gráfica | **JavaFX 21** | Camada `presentation` desacoplada via Facade, DTOs `record` e `Task` assíncrona (UI responsiva em 4–8 GB RAM). |
| Leitura CSV | **Apache Commons CSV (`commons-csv`)** | `CSVParser` / `CSVFormat` em *stream* para `.csv` do PEC. |
| Exportação Excel | **Apache POI (`poi-ooxml`)** | `XSSFWorkbook` para geração `.xlsx` de Busca Ativa (e eventual leitura `.xlsx` se necessário). |
| Exportação PDF | **OpenPDF** | Geração de `.pdf` para Busca Ativa. |
| Banco local | **SQLite (`sqlite-jdbc`)** | Modo WAL, `PRAGMA foreign_keys = ON`, *batch inserts*. |
| Configuração | **Jackson YAML (`jackson-dataformat-yaml`)** | Leitura tipada do `application.yml`. |
| Build/empacotamento | **Maven** + `maven-shade-plugin` | Fat JAR autocontido para Java 21. |

### 2.2 Estrutura de pacotes (monólito modular em camadas)

```text
br.gov.saude.esushelper
├── config/                 # Leitor tipado do application.yml por indicador
├── ingestion/              # Leitura CSV em stream (Commons CSV), OffsetDetector (Regex âncora), SanitizadorLgpd
├── domain/
│   ├── strategy/           # IndicadorStrategy + IndicadorStrategyFactory
│   └── indicadores/        # Um subpacote por indicador (7 indicadores APS)
│       ├── gestacao/
│       ├── infantil/
│       ├── idosa/
│       ├── diabetes/
│       ├── hipertensao/
│       ├── mulher/
│       └── bucal/
├── persistence/            # Conexão SQLite, DDL/migração, Repositories com batch insert
├── reporting/              # Exportação Busca Ativa .xlsx (Apache POI) e .pdf (OpenPDF)
└── presentation/           # IndicadorFacade, DTOs record para JavaFX, Controllers JavaFX
```

### 2.3 Regras arquiteturais

- **Dependências de direção:** `presentation -> domain/config` (via Facade/DTOs), `ingestion -> config/domain`, `persistence -> domain`, `reporting -> domain/persistence` (somente leitura/DTOs conforme desenho). `domain` não depende de JavaFX/POI/SQLite JDBC.
- **Contratos:** DTOs de entrada/saída da UI e relatórios como `record` imutáveis.
- **Assíncrono:** operações de importação/cálculo/exportação executadas fora da JavaFX Application Thread (`Task`/service), com feedback de progresso.
- **Datas:** banco em formato canônico ISO-8601 (`YYYY-MM-DD` / `YYYY-MM-DD HH:MM:SS`) para ordenação/comparação; entrada/saída CSV/UX em `DD/MM/AAAA` convertidas na ingestão/apresentação.
- **Erros:** falhas de layout/parse devem produzir mensagem amigável + log técnico local; nunca vazar stack trace crua para usuário final.

---

## 3. MAPA DOS 7 INDICADORES: CAMINHOS CSV, CLASSES STRATEGY E REGEX

Cada indicador possui caminho de CSV base (fixture), diretório de entrada local, classe `IndicadorStrategy` e chave própria no `application.yml`.

### 3.1 Resumo

| # | Indicador | Status Fase 1 | Strategy | Chave YAML |
|---:|---|---|---|---|
| 1 | Gestação e Puerpério | **ATIVO (ciclo gestacional)** | `GestacaoPuerperioStrategy` | `indicadores.gestacao-puerperio` |
| 2 | Desenvolvimento Infantil | STUB | `DesenvolvimentoInfantilStrategy` | `indicadores.desenvolvimento-infantil` |
| 3 | Pessoa Idosa | STUB | `PessoaIdosaStrategy` | `indicadores.pessoa-idosa` |
| 4 | Diabetes | STUB | `DiabetesStrategy` | `indicadores.diabetes` |
| 5 | Hipertensão | STUB | `HipertensaoStrategy` | `indicadores.hipertensao` |
| 6 | Saúde da Mulher | STUB | `SaudeDaMulherStrategy` | `indicadores.saude-mulher` |
| 7 | Saúde Bucal | STUB | `SaudeBucalStrategy` | `indicadores.saude-bucal` |

### 3.2 Indicador 1 — Gestação e Puerpério (**ATIVO NA FASE 1 — Ciclo Gestacional**)

- **Caminho do CSV Base (Fixture Oficial):** `src/test/resources/fixtures/csv/gestacao_puerperio_base.csv` (cabeçalho na **linha índice 25** e dados a partir da **linha índice 26**).
- **Diretório de Entrada Local (Runtime):** `data/importacao/gestacao-puerperio/`
- **Classe Strategy:** `br.gov.saude.esushelper.domain.indicadores.gestacao.GestacaoPuerperioStrategy`
- **Chave YAML:** `indicadores.gestacao-puerperio`
- **Feature flag obrigatória:** `indicadores.gestacao-puerperio.modulo-puerperio-ativo: false` (Fase 1).

**Padrões Regex e índices base (parametrizados no YAML):**

| Finalidade | Padrão / regra |
|---|---|
| Equipe/INE (Linha 9) | `^Equipe responsável.*?,([^,]+),(\d+)` |
| Lista Temática (Linha 11) | `^Lista temática,Gestação e puerpério` |
| Data Geração (Linha 23) | `^Gerado em\s*,(\d{2}/\d{2}/\d{4})` |
| Âncora de Offset (`dTpa`, índice real 49 vs. cabeçalho 47 -> `offset = +2`) | `^D\s*-\s*(\d{2}/\d{2}/\d{4})\s*-\s*Vacina\s+dTpa.*` (ou `^-`) |
| Campos-chave após offset | `[35]` PA (`^\d{2,3}/\d{2,3}$`), `[37]` Risco (`^(Habitual|Alto)$`), `[38]` DUM (`^\d{4}-\d{2}-\d{2}$`), `[41]` DPP (`^\d{4}-\d{2}-\d{2}$`), `[45]` Qtd consultas PN, `[46]` Qtd até 12 sem, `[47]` Última consulta PN, `[48]` Qtd odonto, `[49]` dTpa, `[51]` Qtd PA, `[52]` Qtd peso+altura, `[53..56]` Exames 1º tri (`^(SIM|NAO|NAO_SE_APLICA)$`), `[57..58]` Exames 3º tri, `[59]` Qtd visitas PN |

**Regra de parsing:** os índices acima são a referência *após* aplicação do offset detectado dinamicamente. Nunca usar índice fixo após coluna 28.

### 3.3 Indicador 2 — Desenvolvimento Infantil (**STUB — Fase Futura**)

- **Caminho do CSV Base:** `src/test/resources/fixtures/csv/desenvolvimento_infantil_base.csv`
- **Diretório de Entrada Local:** `data/importacao/desenvolvimento-infantil/`
- **Classe Strategy:** `br.gov.saude.esushelper.domain.indicadores.infantil.DesenvolvimentoInfantilStrategy`
- **Chave YAML:** `indicadores.desenvolvimento-infantil` (`ativo: false`)
- **Regex de Identificação:** `^Lista temática,(Desenvolvimento infantil|Puericultura|Saúde da criança)`

### 3.4 Indicador 3 — Pessoa Idosa (**STUB — Fase Futura**)

- **Caminho do CSV Base:** `src/test/resources/fixtures/csv/pessoa_idosa_base.csv`
- **Diretório de Entrada Local:** `data/importacao/pessoa-idosa/`
- **Classe Strategy:** `br.gov.saude.esushelper.domain.indicadores.idosa.PessoaIdosaStrategy`
- **Chave YAML:** `indicadores.pessoa-idosa` (`ativo: false`)
- **Regex de Identificação:** `^Lista temática,(Pessoa idosa|Saúde da pessoa idosa)`

### 3.5 Indicador 4 — Diabetes (**STUB — Fase Futura**)

- **Caminho do CSV Base:** `src/test/resources/fixtures/csv/diabetes_base.csv`
- **Diretório de Entrada Local:** `data/importacao/diabetes/`
- **Classe Strategy:** `br.gov.saude.esushelper.domain.indicadores.diabetes.DiabetesStrategy`
- **Chave YAML:** `indicadores.diabetes` (`ativo: false`)
- **Regex de Identificação:** `^Lista temática,Diabetes`

### 3.6 Indicador 5 — Hipertensão (**STUB — Fase Futura**)

- **Caminho do CSV Base:** `src/test/resources/fixtures/csv/hipertensao_base.csv`
- **Diretório de Entrada Local:** `data/importacao/hipertensao/`
- **Classe Strategy:** `br.gov.saude.esushelper.domain.indicadores.hipertensao.HipertensaoStrategy`
- **Chave YAML:** `indicadores.hipertensao` (`ativo: false`)
- **Regex de Identificação:** `^Lista temática,Hipertensão(\s+arterial)?`

### 3.7 Indicador 6 — Saúde da Mulher (**STUB — Fase Futura**)

- **Caminho do CSV Base:** `src/test/resources/fixtures/csv/saude_mulher_base.csv`
- **Diretório de Entrada Local:** `data/importacao/saude-mulher/`
- **Classe Strategy:** `br.gov.saude.esushelper.domain.indicadores.mulher.SaudeDaMulherStrategy`
- **Chave YAML:** `indicadores.saude-mulher` (`ativo: false`)
- **Regex de Identificação:** `^Lista temática,Saúde da mulher`

### 3.8 Indicador 7 — Saúde Bucal (**STUB — Fase Futura**)

- **Caminho do CSV Base:** `src/test/resources/fixtures/csv/saude_bucal_base.csv`
- **Diretório de Entrada Local:** `data/importacao/saude-bucal/`
- **Classe Strategy:** `br.gov.saude.esushelper.domain.indicadores.bucal.SaudeBucalStrategy`
- **Chave YAML:** `indicadores.saude-bucal` (`ativo: false`)
- **Regex de Identificação:** `^Lista temática,Saúde bucal`

### 3.9 Contrato mínimo do `IndicadorStrategy` (referência)

```java
public interface IndicadorStrategy {
    String chaveYaml();
    boolean ativo();
    boolean suportaCabecalho(String linhaListaTematica);
    ResultadoImportacao processar(ArquivoImportacaoEntrada entrada, ContextoExecucao contexto);
}
```

- *Stubs (Fase 1):* `ativo() = false` (ou controlado por YAML), reconhecem cabeçalho e retornam resultado amigável `NAO_ATIVO_FASE_ATUAL` sem cálculo.
- *Gestação/Puerpério (Fase 1):* `ativo() = true`, executa cálculo gestacional (A..H,K), respeitando flag de puerpério desligada.

---

## 4. CICLO DE DESENVOLVIMENTO EM ETAPAS COM CHECKPOINT OBRIGATÓRIO

### 4.1 Etapas

| Etapa | Escopo obrigatório | Entregáveis mínimos |
|---|---|---|
| **Etapa 1** | Setup Maven (Java 21 + JavaFX 21 + Apache Commons CSV + Apache POI + SQLite), `application.yml` com as 7 chaves de indicadores e schema SQLite (`[[02-modelagem-banco]]`). | `pom.xml`, `application.yml`, `V1__init_schema.sql`/bootstrap, estrutura de pacotes, testes de carga de config/schema. |
| **Etapa 2** | Camada `ingestion` (leitor `.csv` em *stream* com **Apache Commons CSV**, detector dinâmico de `offset` usando `src/test/resources/fixtures/csv/gestacao_puerperio_base.csv` e limpeza LGPD). | `CsvIngestionService`, `OffsetDetector`, `SanitizadorLgpd`, testes AVL/PE/regressão/abuso da ingestão. |
| **Etapa 3** | Camada `domain` (`IndicadorStrategy`, `IndicadorStrategyFactory`, os 6 Stubs e a `GestacaoPuerperioStrategy` completa com cálculo DUM/IG, Práticas A..H + K, motor de inferência da Prática E e rastreio Médico/Enfermeiro). | Interface/fábrica, 7 strategies, regras A..H+K, DTOs de domínio, testes de regra. |
| **Etapa 4** | Camada `persistence` e `reporting` (persistência em lote no SQLite, cálculo de score da equipe e exportação Busca Ativa em `.xlsx` via **Apache POI** e `.pdf`). | Repositories JDBC batch, serviço de persistência, exportadores XLSX/PDF, testes de integração. |
| **Etapa 5** | Camada `presentation` (`IndicadorFacade`, DTOs `record` e tela base JavaFX 21 para importação do `.csv` e visualização), empacotamento Fat JAR e testes integrados ponta a ponta. | Facade, DTOs UI, tela JavaFX, Task assíncrona, fat JAR, teste E2E local. |

### 4.2 Regra de Checkpoint (obrigatória)

Ao concluir o código e os testes de **CADA** etapa, o agente DEVE:

1. **(a)** Atualizar `[[04-matriz-rastreabilidade]]`.
2. **(b)** Listar os arquivos criados/modificados e os resultados dos testes (comando executado + resumo).
3. **(c)** **PARAR** e perguntar exatamente (ou equivalente direto):

> "Etapa X concluída e testada. Por favor, avalie os artefatos gerados antes de eu iniciar a Etapa X+1."

**Sem aprovação humana explícita, não iniciar a etapa seguinte.**

---

## 5. PROTOCOLO OBRIGATÓRIO DE TESTES (JUnit 5)

Para cada etapa, implementar obrigatoriamente testes automatizados cobrindo as 4 técnicas abaixo.

### 5.1 Técnicas obrigatórias

#### 1) Análise de Valor Limite (AVL)
Validar fronteiras exatas em dias e quantidades:

| Regra | Limite válido | Limite inválido/adjacente | Esperado |
|---|---:|---:|---|
| Prática A (captação precoce) | 84 dias | 85 dias | 84d = atende; 85d = não atende |
| Prática F (dTpa) | 140 dias | 139 dias | 139d = inválida; 140d = válida (se <=294) |
| Prática F (limite superior) | 294 dias | 295 dias | 294d = válida; 295d = fora da janela |
| Prática H (3º tri) | 196 dias | 195 dias | 195d = `AGUARDANDO JANELA (3º TRI)`; 196d = avalia |
| Gestação ativa/ciclo | 294 dias | 295 dias | 294d = GESTANTE_ATIVA; 295d = CICLO_ENCERRADO |
| Consultas/PA/Peso+Altura | 7 | 6 | 6 = pendente; 7 = concluído |
| Visitas ACS | 3 | 2 | 2 = PENDENTE; 3 = avalia inferência |

#### 2) Particionamento de Equivalência (PE)
- Roteamento das 7 `IndicadorStrategy` pelo cabeçalho `Lista temática`.
- Equipe `eSF_70` vs `eAP_76` (impacto na Prática E / `NAO_SE_APLICA`).
- Exames 1º tri completos vs incompletos (informar qual falta).
- CSV com `offset = 0` vs `offset = +2`.

#### 3) Regressão Orientada a Defeitos
- Testes rodando diretamente sobre `src/test/resources/fixtures/csv/gestacao_puerperio_base.csv`.
- Validar deslocamento de `+2` colunas nas linhas **26 a 41** (dados).
- Validar encoding `ISO-8859-1`.
- Validar leitura via **Apache Commons CSV** (não POI).

#### 4) Critérios de Aceite e Abuso
- Upload/importação de `.csv` corrompido.
- `.csv` de indicador inativo (ex.: `Diabetes`) => reconhecimento + mensagem amigável + sem cálculo.
- DUM futura/inválida.
- Injeção de caracteres especiais em campos textuais.
- Garantia de exclusão do arquivo temporário após erro (LGPD/RNF04).

### 5.2 Padrão de nomenclatura e evidência

- Nomenclatura sugerida: `MetodoOuRegra_Cenario_ResultadoEsperado`.
- Cada teste deve referenciar RF/RNF/BUG no nome ou `@DisplayName`.
- Registrar evidência na `[[04-matriz-rastreabilidade]]`: ID requisito, classe de teste, cenário, resultado.

### 5.3 Comandos mínimos por etapa (referência)

```bash
# Testes unitários/integrados do módulo
mvn test

# Build completo com empacotamento (quando aplicável na etapa)
mvn clean verify
```

> Se a etapa não tiver empacotamento ainda, registrar o comando efetivamente executado e o motivo.

---

## 6. Definition of Done (DoD) por etapa

Uma etapa só está concluída quando:

- [ ] Código da etapa implementado dentro do escopo definido.
- [ ] Sem violações das proibições P01–P08.
- [ ] Testes JUnit 5 da etapa passando (AVL, PE, Regressão, Aceite/Abuso conforme aplicável).
- [ ] `[[04-matriz-rastreabilidade]]` atualizada.
- [ ] Lista de arquivos e resultados de testes apresentada.
- [ ] Checkpoint humano solicitado e resposta de aprovação aguardada.

---

## 7. Riscos controlados por este guardrail

| Risco | Controle |
|---|---|
| Cálculo errado por deslocamento de colunas no CSV | Offset dinâmico ancorado por Regex da dTpa (P04) + regressão com fixture real |
| Ativação indevida de puerpério/outros indicadores | Feature flags + stubs + testes de roteamento (P01/P02) |
| Vazamento de dados locais | Sem rede, limpeza de temporários, log LGPD (P07) |
| Acoplamento de UI com regra/SQL | Facade + DTO records + camadas (P06) |
| Regressão silenciosa | Protocolo JUnit 5 obrigatório + checkpoint (P08) |
