# 05 — Decisões Importantes (Governança / Desvios do Padrão do Banco)

> **Sistema:** e-SUS Helper PET  
> **Papel do documento:** registrar **somente** decisões importantes que desviem do padrão já estabelecido da modelagem/persistência SQLite, após confirmação explícita do usuário.  
> **Documentos monitorados:** [[01-requisitos-sistema]] · [[02-modelagem-banco]] · [[03-regras-arquitetura-testes]] · [[04-matriz-rastreabilidade]]

---

## 1. Regra de ouro

- **NUNCA** gravar, alterar ou dar como definitiva neste banco de decisões uma decisão fora do padrão do banco sem antes apresentar o resumo e **perguntar explicitamente** se o usuário quer armazená-la.
- Se o usuário responder **Não** (ou pedir ajuste): **não** registrar como decisão aprovada; manter o padrão atual do banco (ou aplicar apenas ajuste pontual aprovado).
- Se o usuário responder **Sim** (confirmação explícita): registrar a decisão neste arquivo (e refletir na documentação/DDL correspondente, quando aplicável) e só então prosseguir com a implementação.

---

## 2. O que conta como decisão importante fora do padrão do banco

Disparar o protocolo quando houver mudança que desvie do esquema/padrão definido em `[[02-modelagem-banco]]`, incluindo:

- Criar nova tabela, nova coluna, alterar tipo de dado (ex.: `TEXT` para `INTEGER`), adicionar/remover `NOT NULL`, `UNIQUE`, `CHECK` ou `FOREIGN KEY`.
- Alterar padrão de armazenamento de datas/timestamps (ex.: sair de `YYYY-MM-DD` / `YYYY-MM-DD HH:MM:SS`), mudar PRAGMAs do SQLite (`WAL`, `foreign_keys`, `synchronous`) ou criar/alterar índices.
- Introduzir exceção de regra de negócio/elegibilidade que exija persistência nova ou altere como um dos **7 indicadores** (especialmente `GESTACAO_PUERPERIO` na Fase 1) grava ou lê dados no banco.
- Adotar abordagem alternativa de persistência/mapeamento (ex.: JSON em coluna extra, tabela auxiliar, novo status de enum persistido) não prevista no modelo atual.

---

## 3. Formato obrigatório da pergunta ao usuário (antes de registrar)

> **⚠️ Decisão Importante Fora do Padrão do Banco Detectada**
> * **Origem:** [Decisão tomada por você / Proposta feita por mim (IA)]
> * **O que muda em relação ao padrão atual do banco:** [Descreva objetivamente tabela, coluna, tipo, constraint, índice ou regra de persistência afetada]
> * **Motivo / Contexto:** [Por que isso surgiu — ex.: necessidade do CSV do PEC, regra da Nota Metodológica C3, desempenho em máquina básica/intermediária ou caso de uso da IC]
> * **Impacto / Risco:** [O que pode quebrar, exigir migração ou impactar os 7 indicadores / JavaFX / LGPD]
>
> **Deseja armazenar essa decisão no Banco de Dados de Decisões Importantes?** (Responda **Sim** para registrar ou **Não** para manter o padrão atual.)

---

## 4. Formato de registro (somente com "Sim" explícito)

| Campo | Valor |
|---|---|
| **ID** | `DEC-XXX` (sequencial) |
| **Data** | `YYYY-MM-DD` |
| **Autoria** | `Usuário` \| `IA (aprovado pelo Usuário)` |
| **Indicador / Escopo** | `GESTACAO_PUERPERIO (Fase 1)` \| `Arquitetura Geral (7 Indicadores)` \| `Outro` |
| **Padrão Anterior do Banco** | ... |
| **Decisão Adotada** | ... |
| **Status** | `APROVADA E ARMAZENADA` |

---

## 5. Registro de decisões

_Nenhuma decisão fora do padrão do banco foi registrada até o momento._

<!--
### DEC-001
- **Data:** YYYY-MM-DD
- **Autoria:** Usuário | IA (aprovado pelo Usuário)
- **Indicador / Escopo:** GESTACAO_PUERPERIO (Fase 1) | Arquitetura Geral (7 Indicadores) | Outro
- **Padrão Anterior do Banco:** 
- **Decisão Adotada:** 
- **Impacto / Risco:** 
- **Artefatos atualizados:** (ex.: 02-modelagem-banco.md, V2__....sql, 04-matriz-rastreabilidade.md)
- **Status:** APROVADA E ARMAZENADA
-->
