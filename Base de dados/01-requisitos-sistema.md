# 01 — Requisitos do Sistema (Fonte Única da Verdade)

> **Sistema:** e-SUS Helper PET  
> **Domínio:** Saúde Pública / Atenção Primária à Saúde (APS) — e-SUS APS  
> **Referência normativa:** Nota Metodológica C3 — Cuidado na Gestação e Puerpério (Previne Brasil / e-SUS APS)  
> **Papel do documento:** especificação consolidada de escopo, requisitos funcionais e não funcionais para implementação e validação.  
> **Documentos relacionados:** [[02-modelagem-banco]] · [[03-regras-arquitetura-testes]] · [[04-matriz-rastreabilidade]]

---

## 1. Visão geral

O **e-SUS Helper PET** é uma ferramenta local (*offline-first*) para apoiar equipes de APS na identificação de pendências de cuidado e na busca ativa de gestantes, a partir da **importação manual** de relatórios `.csv` exportados do PEC/e-SUS (Relatório de Condições de Saúde).

O sistema **não substitui** o PEC/e-SUS, **não escreve** no prontuário e **não integra** com APIs externas na Fase 1. Ele calcula indicadores, evidencia dados brutos para auditoria e gera listas de ação para a gestão/equipe.

---

## 2. Escopo da Fase 1 (delimitação obrigatória)

### 2.1 Em escopo (Fase 1)

| Item | Definição |
|---|---|
| **População/ciclo** | Exclusivamente **ciclo gestacional**: da **DUM** até **294 dias** (42ª semana / 42 semanas completas). |
| **Boas práticas ativas** | **A (10 pts), B (9 pts), C (9 pts), D (9 pts), E (9 pts), F (9 pts), G (9 pts), H (9 pts) e K (9 pts)**. |
| **Indicador ativo** | `GestacaoPuerperioStrategy` (restrito ao ciclo gestacional). |
| **Modo de operação** | *Offline-first*, execução local, sem dependência de rede. |
| **Fonte de dados** | Exclusivamente importação manual de arquivos `.csv` extraídos do PEC (Relatório de Condições de Saúde). |
| **Saídas** | Painel local de acompanhamento, evidências brutas e exportação para busca ativa (`.xlsx`/`.pdf`). |

### 2.2 Fora de escopo (Fase 1)

| Item | Status | Controle |
|---|---|---|
| **Prática I** (puerpério) | Desativada na Fase 1 | Feature flag: `indicadores.gestacao-puerperio.modulo-puerperio-ativo: false` |
| **Prática J** (puerpério) | Desativada na Fase 1 | Feature flag: `indicadores.gestacao-puerperio.modulo-puerperio-ativo: false` |
| **Janela puerperal** (42 dias pós-parto) | Não processada na Fase 1 | Habilitação prevista para Fase 2 |
| **Integração online com PEC/e-SUS** | Não implementada | — |
| **Edição de prontuário** | Não implementada | — |
| **Demais indicadores APS** | Stubs/inativos | Ver RF15 |

### 2.3 Premissas e dependências

- O arquivo `.csv` segue o layout do Relatório de Condições de Saúde do PEC, podendo variar por versão/configuração (tratado por RNF02).
- A DUM e datas no CSV são confiáveis para cálculo de IG; inconsistências devem ser sinalizadas para auditoria, não corrigidas automaticamente.
- O tipo de equipe (eSF/eAP) é configurado localmente (`application.yml`) por INE/equipe (RF02/RNF03).
- O sistema deve funcionar em estações básicas/intermediárias da Secretaria (RNF08).

---

## 3. Requisitos Funcionais (RF)

### Matriz resumida

| ID | Nome | Prática/tema | Fase 1 |
|---|---|---:|---|
| RF01 | Identificação e IG | Base | Ativo |
| RF02 | Elegibilidade, tipo de equipe e alertas | Base | Ativo |
| RF03 | Consulta até 12ª semana | A (10) | Ativo |
| RF04 | Total de consultas na gestação | B (9) | Ativo |
| RF05 | Aferições de PA na gestação | C (9) | Ativo |
| RF06 | Peso e altura simultâneos | D (9) | Ativo |
| RF07 | Visitas domiciliares ACS/TACS | E (9) | Ativo |
| RF08 | Vacina dTpa | F (9) | Ativo |
| RF09 | Exames/TR 1º trimestre | G (9) | Ativo |
| RF10 | Exames/TR 3º trimestre | H (9) | Ativo |
| RF11 | Atendimento odontológico | K (9) | Ativo |
| RF12 | Rastreabilidade de profissional | Auditoria | Ativo |
| RF13 | Evidência bruta do CSV | Auditoria | Ativo |
| RF14 | Pontuação individual e da equipe | Consolidação | Ativo |
| RF15 | Arquitetura extensível por Strategy | Arquitetura | Ativo (gestação) / Stubs |
| RF16 | Ingestão manual de CSV | Entrada | Ativo |

---

### RF01 — Identificação da gestante e cálculo da Idade Gestacional (IG)

**Objetivo:** identificar univocamente a gestante e calcular a IG para classificação do ciclo.

**Entradas (CSV/config):** Nome, CPF, CNS, Data de nascimento, Microárea, Equipe/INE, DUM, data de referência (data de importação/cálculo).

**Regras:**
- Calcular idade gestacional em dias e semanas:
  - $$IG_{dias} = Data_{referencia} - DUM$$
  - $$IG_{semanas} = \left\lfloor \frac{IG_{dias}}{7} \right\rfloor$$
- Classificação do ciclo:
  - **Gestante Ativa:** $IG_{dias} \le 294$
  - **Ciclo Encerrado (gestacional):** $IG_{dias} > 294$ (fora da janela gestacional da Fase 1; não pontua como gestante ativa)

**Saída:** cadastro normalizado da gestante + IG em dias/semanas + status do ciclo.

**Critérios de aceite:**
- Dado DUM válida, o sistema exibe IG em dias e semanas.
- Registro com $IG_{dias} = 294$ é classificado como Gestante Ativa.
- Registro com $IG_{dias} = 295$ é classificado como Ciclo Encerrado.

---

### RF02 — Elegibilidade, tipo de equipe e alertas de segurança

**Objetivo:** garantir que apenas registros elegíveis entrem no cálculo e sinalizar situações de risco/abandono.

**Regras:**
- **Tipo de equipe:** identificar se a equipe é **eSF (70)** ou **eAP (76)** via `application.yml` (por INE/equipe). O tipo impacta a aplicabilidade de práticas (ex.: RF07).
- **Isolamento histórico:** registros com $IG_{dias} > 336$ devem ser isolados em **histórico** (não aparecem como gestação ativa na Fase 1).
- **Alerta de possível abandono/mudança/aborto:**
  - Emitir tag `POSSÍVEL ABORTO / MUDANÇA / ABANDONO` quando:
    - $IG_{semanas} > 20$ **e**
    - $Dias\_sem\_contato > 90$, considerando ausência simultânea de:
      - consulta médica,
      - consulta de enfermagem,
      - visita domiciliar de ACS.

**Saída:** flag de elegibilidade, tipo de equipe, tags de alerta, motivo da exclusão/isolamento.

**Critérios de aceite:**
- Gestante com eAP 76 tem práticas não aplicáveis marcadas corretamente (RF07).
- Registro com $IG_{dias} > 336$ não entra na lista ativa.
- Registro com IG > 20 semanas e 91 dias sem os três tipos de contato recebe a tag de alerta.

---

### RF03 — Prática A (10 pts): captação precoce

**Regra:** gestante com **pelo menos 1 consulta** com médico(a) ou enfermeiro(a) até a **12ª semana**.

- Critério temporal: $IG_{dias} \le 84$ no momento da primeira consulta válida de pré-natal (médico/enfermeiro).
- Pontuação: **10 pontos** se concluída; **0** se não concluída.

**Evidência:** data da consulta, profissional/tipo, IG na data.

---

### RF04 — Prática B (9 pts): total de consultas

**Regra:** gestante com **7 ou mais consultas** de pré-natal com médico(a) ou enfermeiro(a) durante a gestação.

- Contagem: $N_{consultas\_med\_enf} \ge 7$ dentro da janela gestacional válida ($DUM \le data\_consulta \le DUM + 294$).
- Pontuação: **9 pontos** se concluída; **0** se não concluída.

**Evidência:** lista/contagem de consultas válidas com datas.

---

### RF05 — Prática C (9 pts): aferições de Pressão Arterial (PA)

**Regra:** **7 ou mais aferições de PA** registradas durante a gestação.

- Contagem: $N_{PA} \ge 7$ na janela gestacional.
- Pontuação: **9 pontos** se concluída; **0** se não concluída.

**Evidência:** contagem e datas dos registros de PA encontrados no CSV.

---

### RF06 — Prática D (9 pts): peso e altura simultâneos

**Regra:** **7 ou mais medições** de **peso e altura no mesmo dia** durante a gestação.

- Contagem: $N_{peso\_altura\_mesmo\_dia} \ge 7$.
- Um dia só conta quando ambos os campos (peso e altura) estão presentes no mesmo registro/data.
- Pontuação: **9 pontos** se concluída; **0** se não concluída.

**Evidência:** datas em que o par peso+altura foi identificado.

---

### RF07 — Prática E (9 pts): visitas domiciliares ACS/TACS (com inferência)

**Regra:** **3 ou mais visitas domiciliares** de ACS/TACS durante a gestação, com avaliação de consistência temporal.

- Contagem: $N_{visitas\_ACS\_TACS} \ge 3$.
- Aplicabilidade: **não se aplica** para equipe **eAP (76)**.

**Motor de inferência (3 estados + não aplicável):**

| Estado | Condição | Significado operacional |
|---|---|---|
| `CONCLUIDO` | $N_{visitas} \ge 3$ **e** Prática A concluída | Critério atendido com captação compatível |
| `ATENCAO_REVISAR_PRONTUARIO` | $N_{visitas} \ge 3$ **e** (captação tardia **ou** visita muito antiga/inconsistente) | Contagem atingida, mas há indício de inconsistência que exige auditoria |
| `PENDENTE` | $N_{visitas} < 3$ | Critério quantitativo não atingido |
| `NAO_SE_APLICA` | Equipe tipo eAP (76) | Prática não exigida para o tipo de equipe |

**Regras de inferência (configuráveis em RNF03):**
- *Captação tardia:* Prática A não concluída (sem consulta médico/enfermeiro até 84 dias).
- *Visita muito antiga/inconsistente:* visita registrada fora da janela esperada ou com distância temporal que indique registro inconsistente com o acompanhamento atual (parâmetros em `application.yml`).

**Pontuação:**
- eSF (70): 9 pontos quando `CONCLUIDO`; 0 nos demais estados.
- eAP (76): prática `NAO_SE_APLICA` (excluída do denominador individual, conforme regra de cálculo definida em RF14).

**Evidência:** datas das visitas, tipo de profissional (ACS/TACS), estado inferido e motivo.

---

### RF08 — Prática F (9 pts): imunização dTpa

**Regra:** 1 dose de **dTpa** (código **57**) aplicada na janela gestacional válida.

- Extração: identificar registro por Regex no campo de imunizações, padrão esperado:
  - `D - dd/MM/yyyy - Vacina dTpa adulto` (conforme layout observado no CSV; Regex parametrizável por RNF03).
- Janela de validade:
  - $$IG_{dias\_aplicacao} \ge 140 \land IG_{dias\_aplicacao} \le 294$$
  - (equivalente a partir da 20ª semana, dentro da gestação)
- Pontuação: **9 pontos** se houver ao menos uma dose válida; **0** caso contrário.

**Evidência:** data da dose extraída, código/descrição da vacina, IG no dia da aplicação, trecho bruto do campo.

---

### RF09 — Prática G (9 pts): exames/TR do 1º trimestre

**Regra:** exames/testes rápidos do 1º trimestre com resultado/registro positivo para presença dos quatro marcadores.

- Componentes obrigatórios (todos `SIM`):
  - Sífilis
  - HIV
  - Hepatite B
  - Hepatite C
- Condição de conclusão: $Sifilis=SIM \land HIV=SIM \land HepB=SIM \land HepC=SIM$.
- Quando incompleto, o sistema deve informar **explicitamente qual(is) falta(m)**.

**Pontuação:** **9 pontos** se completo; **0** se incompleto.

**Evidência:** valor bruto de cada componente (SIM/NÃO/ausente) e lista de pendências.

---

### RF10 — Prática H (9 pts): exames/TR do 3º trimestre

**Regra:** exames/testes rápidos do 3º trimestre para Sífilis e HIV.

- Componentes obrigatórios (ambos `SIM`):
  - Sífilis
  - HIV
- Condição de conclusão: $Sifilis=SIM \land HIV=SIM$.
- Regra de janela:
  - Se $IG_{dias} < 196$ (IG < 28 semanas / antes do 3º trimestre), retornar status **`AGUARDANDO JANELA (3º TRI)`** (não marcar como concluído nem como falha definitiva).
  - Se $IG_{dias} \ge 196$, avaliar conclusão/pendência.

**Pontuação:** **9 pontos** se completo dentro da janela elegível; **0** se em janela elegível e incompleto; **pendente/aguardando** quando fora da janela.

**Evidência:** IG atual, status da janela, valores de Sífilis/HIV e pendências.

---

### RF11 — Prática K (9 pts): atendimento odontológico

**Regra:** pelo menos **1 atendimento odontológico** durante a gestação.

- Critério: $N_{atend\_odonto} \ge 1$ na janela gestacional.
- Pontuação: **9 pontos** se concluído; **0** se não concluído.

**Evidência:** data(s) do atendimento odontológico.

---

### RF12 — Rastreabilidade de profissional

**Objetivo:** permitir auditoria de quem realizou o atendimento e consistência temporal.

**Regras:**
- Identificar e exibir categoria profissional quando disponível (ex.: Médico, Enfermeiro, ACS/TACS, Odontologia).
- Cruzar campos:
  - `Dias/Meses desde o último atendimento` (CSV)
  - `DUM`
  - `Data da última consulta de pré-natal` (quando disponível/derivada)
- Sinalizar inconsistências (ex.: última consulta calculada incompatível com DUM/janela gestacional).

**Saída:** trilha de auditoria por registro (quem, quando, tipo de atendimento, fonte no CSV).

---

### RF13 — Evidência bruta para auditoria

**Objetivo:** garantir transparência do cálculo para a gestão e conferência com o PEC.

**Regras:**
- Exibir, por gestante e por prática, a **evidência bruta extraída do `.csv`** usada no cálculo (valor original do campo, data interpretada, contagem resultante).
- Não ocultar campos vazios/ausentes; marcar como `AUSENTE`/`NÃO INFORMADO`.
- Permitir rastrear o resultado calculado até a linha/coluna de origem (ou identificador de linha de importação).

**Saída:** painel/seção de auditoria com "valor bruto" x "valor interpretado" x "regra aplicada".

---

### RF14 — Pontuação individual e da equipe

**Objetivo:** consolidar desempenho por gestante e por equipe/microárea.

**Regras de cálculo (Fase 1):**
- Práticas consideradas na Fase 1: A, B, C, D, E, F, G, H, K (total máximo nominal = **82 pontos**).
- Práticas I e J excluídas na Fase 1 (feature flag desativada).
- Para práticas `NAO_SE_APLICA` (ex.: E em eAP 76), excluir a prática do denominador máximo individual.

**Fórmula:**
$$P_{obtidos} = \sum pontos\_praticas\_aplicaveis\_concluidas$$
$$P_{max\_aplicavel} = \sum pontos\_praticas\_aplicaveis$$
$$Percentual = \begin{cases}
\frac{P_{obtidos}}{P_{max\_aplicavel}} \times 100, & \text{se } P_{max\_aplicavel} > 0 \\
0, & \text{se } P_{max\_aplicavel} = 0
\end{cases}$$

**Classificação:**

| Faixa | Classificação |
|---|---|
| $> 75\%$ e $\le 100\%$ | Ótimo |
| $> 50\%$ e $\le 75\%$ | Bom |
| $> 25\%$ e $\le 50\%$ | Suficiente |
| $\le 25\%$ | Regular |

**Saídas:** percentual individual, percentual agregado por equipe/microárea, classificação e detalhamento por prática.

---

### RF15 — Arquitetura extensível por Strategy (7 indicadores APS)

**Objetivo:** permitir evolução para os 7 indicadores da APS sem reescrever o núcleo.

**Regra de design:** cada indicador implementa contrato comum `IndicadorStrategy` (cálculo, elegibilidade, pendências, pontuação, evidências).

| # | Strategy | Status Fase 1 | Observação |
|---:|---|---|---|
| 1 | `GestacaoPuerperioStrategy` | **Ativo** | Restrito ao ciclo gestacional; puerpério controlado por feature flag |
| 2 | `DesenvolvimentoInfantilStrategy` | Stub/Inativo | Sem cálculo na Fase 1 |
| 3 | `PessoaIdosaStrategy` | Stub/Inativo | Sem cálculo na Fase 1 |
| 4 | `DiabetesStrategy` | Stub/Inativo | Sem cálculo na Fase 1 |
| 5 | `HipertensaoStrategy` | Stub/Inativo | Sem cálculo na Fase 1 |
| 6 | `SaudeDaMulherStrategy` | Stub/Inativo | Sem cálculo na Fase 1 |
| 7 | `SaudeBucalStrategy` | Stub/Inativo | Sem cálculo na Fase 1 |

**Critérios de aceite:**
- O sistema registra as 7 estratégias.
- Apenas `GestacaoPuerperioStrategy` executa cálculo na Fase 1.
- Stubs retornam status "não implementado/inativo" sem quebrar a importação.

---

### RF16 — Ingestão por importação manual de arquivo `.csv`

**Objetivo:** alimentar o sistema com dados do PEC de forma local e controlada.

**Regras:**
- Entrada exclusivamente por **seleção local** de arquivo `.csv` (Relatório de Condições de Saúde do PEC).
- Leitura em *stream* com **Apache Commons CSV** (sem carregar arquivo inteiro desnecessariamente em memória).
- Validar codificação, separador, cabeçalho esperado e presença de colunas mínimas.
- Em caso de layout divergente, aplicar detecção dinâmica (RNF02) e registrar log de mapeamento.
- Nenhuma busca automática em diretórios/redes; o usuário escolhe o arquivo.

**Saída:** lote de importação com status (sucesso/parcial/falha), total de linhas lidas, válidas, ignoradas e erros por linha.

---

## 4. Requisitos Não Funcionais (RNF)

| ID | Categoria | Requisito | Critério de verificação |
|---|---|---|---|
| RNF01 | Arquitetura | Monolito modular em camadas: `config`, `ingestion`, `domain`, `persistence`, `reporting`, `presentation`, em **Java 21**. | Estrutura de pacotes/módulos corresponde às camadas; build em Java 21. |
| RNF02 | Resiliência de layout | Uso de **Apache Commons CSV** + detecção dinâmica de *offset* ancorada via Regex da dTpa para corrigir deslocamento de +2 colunas causado por vírgulas decimais em peso/altura. | Importação de CSV com layout deslocado mantém extração correta da dTpa e campos subsequentes. |
| RNF03 | Parametrização | Regras, Regex, prazos, pesos, INEs e feature flags externalizados em `application.yml`. | Alteração de parâmetro em YAML altera comportamento sem mudança de código (quando previsto). |
| RNF04 | LGPD e privacidade | Banco **SQLite 100% local**, **zero tráfego externo**, limpeza automática de arquivos temporários. | Sem chamadas de rede; dados persistidos localmente; temporários removidos ao final do processamento. |
| RNF05 | Exportação | Geração de lista de busca ativa em **.xlsx** (Apache POI) e **.pdf**, com filtro por microárea/equipe. | Arquivos gerados abrem corretamente e respeitam filtros aplicados. |
| RNF06 | Empacotamento | Build Maven gerando **Fat JAR autocontido** para **Java 21**. | JAR executável em ambiente com Java 21 compatível. |
| RNF07 | UI readiness | Back-end preparado para JavaFX via **DTOs `record` imutáveis** e **processamento assíncrono**. | Camada de apresentação consome DTOs; operações de importação/cálculo não bloqueiam UI. |
| RNF08 | Desempenho | Baixo consumo de memória para operar em máquinas locais básicas/intermediárias (ex.: 4 GB a 8 GB de RAM). | Importação em *stream*; processamento concluído sem exigir heap elevada; sem carga integral desnecessária do arquivo. |

### RNF03 — Parâmetros mínimos esperados (referência)

```yaml
indicadores:
  gestacao-puerperio:
    ativo: true
    modulo-puerperio-ativo: false   # Fase 1: práticas I/J desativadas
    janela-gestacao-dias: 294
    janela-historico-dias: 336
    limite-captacao-precoce-dias: 84
    limite-3o-trimestre-dias: 196
    dtpa-ig-min-dias: 140
    dtpa-ig-max-dias: 294
    alerta-abandono-ig-semanas-min: 20
    alerta-abandono-dias-sem-contato: 90
    visitas-acs-minimas: 3
    consultas-minimas: 7
    pa-minimas: 7
    peso-altura-minimos: 7

equipes:
  mapeamento-tipo:
    # INE/equipe -> eSF(70) | eAP(76)

ingestao:
  csv:
    dtpa-regex: "D\\s*-\\s*(\\d{2}/\\d{2}/\\d{4})\\s*-\\s*Vacina dTpa adulto"
    detectar-offset-dtpa: true
```

> Os nomes finais das chaves podem ser refinados na implementação, mas os **valores e comportamentos** acima são obrigatórios.

---

## 5. Regras de negócio transversais

| Regra | Descrição |
|---|---|
| RB01 | A Fase 1 avalia apenas gestação (DUM a 294 dias). Puerpério não é calculado. |
| RB02 | Toda prática deve gerar resultado com estado, pontuação e evidência. |
| RB03 | Prática não aplicável não penaliza a gestante (ajuste de denominador). |
| RB04 | Dados ausentes não devem ser inferidos como atendidos; devem gerar pendência/ausência. |
| RB05 | O CSV é fonte de auditoria; o sistema preserva o valor bruto exibido. |
| RB06 | Divergência de layout não pode interromper silenciosamente: deve ser registrada em log/relatório de importação. |
| RB07 | Cálculos devem ser determinísticos para o mesmo CSV + mesma configuração. |

---

## 6. Critérios de aceite globais (Fase 1)

1. Importar um CSV válido gera lista de gestantes ativas/encerradas com IG correta.
2. Práticas A, B, C, D, E, F, G, H, K são calculadas e exibidas com pontuação e evidência.
3. Práticas I e J não aparecem como ativas (feature flag desligada).
4. Gestante eAP 76 não é penalizada pela Prática E.
5. dTpa é reconhecida por Regex mesmo com deslocamento de colunas por vírgula decimal.
6. Exportações `.xlsx` e `.pdf` são geradas com filtro por microárea/equipe.
7. Nenhum dado é enviado para fora da máquina local.
8. Processamento ocorre de forma assíncrona e não trava a interface.

---

## 7. Rastreabilidade e próximos documentos

- Modelagem de dados e persistência local: [[02-modelagem-banco]]
- Arquitetura, camadas, padrões e estratégia de testes: [[03-regras-arquitetura-testes]]
- Mapeamento RF/RNF -> implementação -> testes: [[04-matriz-rastreabilidade]]

---

## 8. Histórico de decisões de escopo (Fase 1)

| Data | Decisão | Impacto |
|---|---|---|
| 2026-12-12 | Fase 1 restrita ao ciclo gestacional (até 294 dias) | Práticas I/J desativadas por feature flag |
| 2026-12-12 | Fonte única de entrada: CSV manual do PEC | Sem integração online; foco em operação local |
| 2026-12-12 | 7 indicadores APS modelados por Strategy, com 6 stubs | Base extensível sem ampliar escopo funcional da Fase 1 |
| 2026-12-12 | UI alvo JavaFX com back-end pronto via DTOs/async | Permite evolução de interface sem acoplamento ao cálculo |
