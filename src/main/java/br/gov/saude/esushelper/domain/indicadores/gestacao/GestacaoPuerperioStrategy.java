package br.gov.saude.esushelper.domain.indicadores.gestacao;

import br.gov.saude.esushelper.config.AppConfig;
import br.gov.saude.esushelper.config.IndicadorConfig;
import br.gov.saude.esushelper.domain.model.*;
import br.gov.saude.esushelper.domain.strategy.IndicadorStrategy;
import br.gov.saude.esushelper.ingestion.model.CsvGestanteRow;
import br.gov.saude.esushelper.ingestion.model.CsvImportResult;

import java.time.LocalDate;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class GestacaoPuerperioStrategy implements IndicadorStrategy {

    private final AppConfig appConfig;
    private final IndicadorConfig cfg;
    private final CalculadoraIdadeGestacional calc = new CalculadoraIdadeGestacional();
    private final Pattern identificacaoPattern;
    private final Pattern dtpaPattern;

    public GestacaoPuerperioStrategy(AppConfig appConfig) {
        this.appConfig = appConfig;
        this.cfg = appConfig.indicadores().get("gestacao-puerperio");
        this.identificacaoPattern = br.gov.saude.esushelper.domain.strategy.ListaTematicaMatcher.compilar(cfg.regexIdentificacao());
        this.dtpaPattern = Pattern.compile(appConfig.ingestao().csv().dtpaRegex());
    }

    @Override
    public String chaveYaml() { return "gestacao-puerperio"; }

    @Override
    public boolean ativo() { return cfg != null && cfg.ativo(); }

    @Override
    public boolean suportaListaTematica(String listaTematica) {
        return br.gov.saude.esushelper.domain.strategy.ListaTematicaMatcher.corresponde(identificacaoPattern, listaTematica);
    }

    @Override
    public ResultadoIndicador processar(CsvImportResult csv, ContextoExecucao contexto) {
        LocalDate referencia = contexto != null && contexto.dataReferencia() != null ? contexto.dataReferencia() : LocalDate.now();
        String tipoEquipe = resolverTipoEquipe(csv.equipeIne());
        List<GestanteAvaliacao> gestantes = new ArrayList<>();
        for (CsvGestanteRow row : csv.registros()) {
            gestantes.add(avaliarGestante(row, referencia, tipoEquipe));
        }
        return new ResultadoIndicador(
                TipoIndicador.GESTACAO_PUERPERIO,
                "PROCESSADO",
                "Indicador Gestação e Puerpério processado (Fase 1 - ciclo gestacional).",
                csv.equipeNome(),
                csv.equipeIne(),
                tipoEquipe,
                csv.offsetDetectado(),
                gestantes,
                csv.avisos()
        );
    }

    private String resolverTipoEquipe(String ine) {
        if (ine == null) return "NAO_INFORMADO";
        String tipo = appConfig.equipes().mapeamentoTipo().get(ine.trim());
        return tipo == null || tipo.isBlank() ? "NAO_INFORMADO" : tipo;
    }

    private GestanteAvaliacao avaliarGestante(CsvGestanteRow row, LocalDate referencia, String tipoEquipe) {
        LocalDate dum = calc.parseDataFlexivel(row.dum());
        Integer igDias = calc.calcularDias(dum, referencia);
        Integer igSemanas = calc.calcularSemanas(igDias);
        boolean dumInvalida = dum == null || igDias == null || igDias < 0;
        boolean dumFutura = dum != null && dum.isAfter(referencia);

        List<String> alertas = new ArrayList<>();
        StatusCicloGestacao statusCiclo = resolverStatusCiclo(igDias, igSemanas, row, dumInvalida || dumFutura, alertas);
        boolean elegivelPontuacaoAtiva = !dumInvalida && !dumFutura && igDias != null && igDias <= cfg.janelaGestacaoDias() && igDias <= cfg.janelaHistoricoDias();

        List<AvaliacaoCriterio> criterios = new ArrayList<>();
        if (!dumInvalida && !dumFutura && igDias != null && igDias <= cfg.janelaHistoricoDias()) {
            // Somente avalia critérios quando há DUM válida; histórico >336 é isolado mas não pontuado.
            boolean dentroJanelaGestacional = igDias <= cfg.janelaGestacaoDias();
            criterios.add(avaliarA(row, igDias, dentroJanelaGestacional));
            criterios.add(avaliarB(row, dentroJanelaGestacional));
            criterios.add(avaliarC(row, dentroJanelaGestacional));
            criterios.add(avaliarD(row, dentroJanelaGestacional));
            criterios.add(avaliarE(row, igSemanas, tipoEquipe, dentroJanelaGestacional, criterios));
            criterios.add(avaliarF(row, dum, dentroJanelaGestacional));
            criterios.add(avaliarG(row, dentroJanelaGestacional));
            criterios.add(avaliarH(row, igDias, dentroJanelaGestacional));
            criterios.add(avaliarK(row, dentroJanelaGestacional));
        } else if (dumFutura || dumInvalida) {
            alertas.add("DUM inválida/futura: registro não elegível para cálculo de IG/práticas.");
        }

        int pontuacaoObtida = criterios.stream().mapToInt(AvaliacaoCriterio::pontosObtidos).sum();
        int pontuacaoMaxima = criterios.stream().filter(c -> c.statusAvaliacao() != StatusAvaliacao.NAO_SE_APLICA)
                .mapToInt(AvaliacaoCriterio::pontosPossiveis).sum();
        double percentual = pontuacaoMaxima > 0 ? (pontuacaoObtida * 100.0 / pontuacaoMaxima) : 0.0;
        ClassificacaoDesempenho classificacao = ClassificacaoDesempenho.porPercentual(percentual);

        String rastreioJson = montarRastreioProfissionalJson(row, dum, referencia);

        return new GestanteAvaliacao(
                row.nome(), row.cpf(), row.cns(), row.dataNascimento(), row.evidenciasBrutas().getOrDefault("telefone-celular", ""), row.microarea(),
                row.dum(), row.dpp(), igDias, igSemanas, row.riscoGestacional(),
                statusCiclo, tipoEquipe, elegivelPontuacaoAtiva,
                pontuacaoObtida, pontuacaoMaxima, percentual, classificacao,
                rastreioJson,
                row.dtpa(), row.sifilis1Tri(), row.hiv1Tri(), row.hepatiteB1Tri(), row.hepatiteC1Tri(), row.sifilis3Tri(), row.hiv3Tri(),
                criterios, alertas
        );
    }

    private StatusCicloGestacao resolverStatusCiclo(Integer igDias, Integer igSemanas, CsvGestanteRow row, boolean dumInvalidaOuFutura, List<String> alertas) {
        if (dumInvalidaOuFutura || igDias == null || igSemanas == null) return StatusCicloGestacao.CICLO_ENCERRADO;
        if (igDias > cfg.janelaHistoricoDias()) {
            return StatusCicloGestacao.CICLO_ENCERRADO;
        }
        boolean alertaAbandono = igSemanas > cfg.alertaAbandonoIgSemanasMin()
                && diasSemContato(row) > cfg.alertaAbandonoDiasSemContato();
        if (alertaAbandono) {
            alertas.add("POSSÍVEL ABORTO / MUDANÇA / ABANDONO");
            return StatusCicloGestacao.POSSIVEL_ABORTO_ABANDONO;
        }
        if (igDias > cfg.janelaGestacaoDias()) return StatusCicloGestacao.CICLO_ENCERRADO;
        return StatusCicloGestacao.GESTANTE_ATIVA;
    }

    private int diasSemContato(CsvGestanteRow row) {
        // Usa campo "meses desde o último atendimento" quando disponível como proxy simples; se vazio, considera 0.
        // RF02 exige ausência simultânea de consulta med/enf e visita ACS: aproximação conservadora baseada no campo disponível.
        // Regra detalhada de cruzamento clínico será refinada na Etapa 4 com evidências persistidas.
        String raw = row.mesesDesdeUltimoAtendimento();
        Integer meses = parseInt(raw);
        if (meses != null) return meses * 30;
        return 0;
    }

    private AvaliacaoCriterio avaliarA(CsvGestanteRow row, Integer igDias, boolean dentroJanelaGestacional) {
        int peso = cfg.pesos().getOrDefault("A", 10);
        Integer qtdAte12 = parseInt(row.qtdConsultasAte12Sem());
        // Regra: >=1 consulta até 12ª semana (<=84 dias). Usamos qtdConsultasAte12Sem como evidência principal.
        boolean concluido = dentroJanelaGestacional && qtdAte12 != null && qtdAte12 >= 1 && igDias != null;
        // Se não há contagem, não inferir como atendido.
        String evidencia = "qtdConsultasAte12Sem=" + safe(row.qtdConsultasAte12Sem()) + "; dataUltimaConsultaPreNatal=" + safe(row.dataUltimaConsultaPreNatal());
        String just = concluido ? "Consulta médico/enfermeiro registrada até 12ª semana (<=84 dias)." : "Não há evidência de consulta até 12ª semana (<=84 dias).";
        return new AvaliacaoCriterio("A", "Captação precoce (1ª consulta até 12ª semana)", concluido ? StatusAvaliacao.CONCLUIDO : StatusAvaliacao.PENDENTE,
                concluido ? peso : 0, peso, evidencia, just);
    }

    private AvaliacaoCriterio avaliarB(CsvGestanteRow row, boolean dentroJanelaGestacional) {
        int peso = cfg.pesos().getOrDefault("B", 9);
        Integer qtd = parseInt(row.qtdConsultasPreNatal());
        boolean concluido = dentroJanelaGestacional && qtd != null && qtd >= cfg.consultasMinimas();
        return new AvaliacaoCriterio("B", ">=7 consultas de pré-natal (médico/enfermeiro)", concluido ? StatusAvaliacao.CONCLUIDO : StatusAvaliacao.PENDENTE,
                concluido ? peso : 0, peso, "qtdConsultasPreNatal=" + safe(row.qtdConsultasPreNatal()),
                concluido ? "Total de consultas >= " + cfg.consultasMinimas() + "." : "Total de consultas < " + cfg.consultasMinimas() + " ou ausente.");
    }

    private AvaliacaoCriterio avaliarC(CsvGestanteRow row, boolean dentroJanelaGestacional) {
        int peso = cfg.pesos().getOrDefault("C", 9);
        Integer qtd = parseInt(row.qtdAfericoesPa());
        boolean concluido = dentroJanelaGestacional && qtd != null && qtd >= cfg.paMinimas();
        return new AvaliacaoCriterio("C", ">=7 aferições de Pressão Arterial", concluido ? StatusAvaliacao.CONCLUIDO : StatusAvaliacao.PENDENTE,
                concluido ? peso : 0, peso, "qtdAfericoesPa=" + safe(row.qtdAfericoesPa()),
                concluido ? "Aferições de PA >= " + cfg.paMinimas() + "." : "Aferições de PA < " + cfg.paMinimas() + " ou ausente.");
    }

    private AvaliacaoCriterio avaliarD(CsvGestanteRow row, boolean dentroJanelaGestacional) {
        int peso = cfg.pesos().getOrDefault("D", 9);
        Integer qtd = parseInt(row.qtdPesoAlturaMesmoDia());
        boolean concluido = dentroJanelaGestacional && qtd != null && qtd >= cfg.pesoAlturaMinimos();
        return new AvaliacaoCriterio("D", ">=7 registros simultâneos de peso e altura", concluido ? StatusAvaliacao.CONCLUIDO : StatusAvaliacao.PENDENTE,
                concluido ? peso : 0, peso, "qtdPesoAlturaMesmoDia=" + safe(row.qtdPesoAlturaMesmoDia()),
                concluido ? "Peso+altura no mesmo dia >= " + cfg.pesoAlturaMinimos() + "." : "Peso+altura no mesmo dia < " + cfg.pesoAlturaMinimos() + " ou ausente.");
    }

    private AvaliacaoCriterio avaliarE(CsvGestanteRow row, Integer igSemanas, String tipoEquipe, boolean dentroJanelaGestacional, List<AvaliacaoCriterio> criteriosJaAvaliados) {
        int peso = cfg.pesos().getOrDefault("E", 9);
        if ("eAP_76".equalsIgnoreCase(tipoEquipe)) {
            return new AvaliacaoCriterio("E", ">=3 visitas domiciliares ACS/TACS", StatusAvaliacao.NAO_SE_APLICA,
                    0, 0, "qtdVisitasAcsTacs=" + safe(row.qtdVisitasAcsTacs()) + "; tipoEquipe=" + tipoEquipe,
                    "Prática E não se aplica para equipe eAP (76).");
        }
        Integer qtd = parseInt(row.qtdVisitasAcsTacs());
        boolean praticaAConcluida = parseInt(row.qtdConsultasAte12Sem()) != null && parseInt(row.qtdConsultasAte12Sem()) >= 1;
        boolean captacaoTardia = !praticaAConcluida;
        boolean visitaMuitoAntiga = false; // sem data individual de visita no CSV base; regra permanece configurável/expandível
        if (qtd != null && qtd >= cfg.visitasAcsMinimas()) {
            if (praticaAConcluida && !visitaMuitoAntiga) {
                return new AvaliacaoCriterio("E", ">=3 visitas domiciliares ACS/TACS", StatusAvaliacao.CONCLUIDO,
                        peso, peso, "qtdVisitasAcsTacs=" + safe(row.qtdVisitasAcsTacs()), "Visitas >=3 e captação precoce concluída (CONCLUIDO).");
            }
            String motivo = captacaoTardia ? "captação tardia (Prática A não concluída)" : "visita muito antiga/inconsistente";
            return new AvaliacaoCriterio("E", ">=3 visitas domiciliares ACS/TACS", StatusAvaliacao.ATENCAO_REVISAR,
                    0, peso, "qtdVisitasAcsTacs=" + safe(row.qtdVisitasAcsTacs()),
                    "ATENÇÃO / REVISAR PRONTUÁRIO: visitas >=3, porém " + motivo + ".");
        }
        return new AvaliacaoCriterio("E", ">=3 visitas domiciliares ACS/TACS", StatusAvaliacao.PENDENTE,
                0, peso, "qtdVisitasAcsTacs=" + safe(row.qtdVisitasAcsTacs()), "Visitas ACS/TACS < 3 ou ausente.");
    }

    private AvaliacaoCriterio avaliarF(CsvGestanteRow row, LocalDate dum, boolean dentroJanelaGestacional) {
        int peso = cfg.pesos().getOrDefault("F", 9);
        String bruto = safe(row.dtpa());
        Matcher m = dtpaPattern.matcher(bruto);
        if (dum == null) {
            return new AvaliacaoCriterio("F", "Vacina dTpa aplicada na janela gestacional", StatusAvaliacao.PENDENTE, 0, peso, "dtpa=" + bruto, "DUM ausente/inválida para validar janela da dTpa.");
        }
        if (m.matches()) {
            LocalDate dataDose = calc.parseDataFlexivel(m.group(1));
            Integer igDose = calc.calcularDias(dum, dataDose);
            if (igDose != null && igDose >= cfg.dtpaIgMinDias() && igDose <= cfg.dtpaIgMaxDias()) {
                return new AvaliacaoCriterio("F", "Vacina dTpa aplicada na janela gestacional", StatusAvaliacao.CONCLUIDO, peso, peso,
                        "dtpa=" + bruto, "dTpa válida com IG na aplicação = " + igDose + " dias (janela " + cfg.dtpaIgMinDias() + "-" + cfg.dtpaIgMaxDias() + ").");
            }
            return new AvaliacaoCriterio("F", "Vacina dTpa aplicada na janela gestacional", StatusAvaliacao.PENDENTE, 0, peso,
                    "dtpa=" + bruto, "dTpa fora da janela. IG na aplicação=" + (igDose == null ? "inválida" : igDose + " dias") + " (esperado " + cfg.dtpaIgMinDias() + "-" + cfg.dtpaIgMaxDias() + ").");
        }
        return new AvaliacaoCriterio("F", "Vacina dTpa aplicada na janela gestacional", StatusAvaliacao.PENDENTE, 0, peso,
                "dtpa=" + bruto, "Dose de dTpa não encontrada/sem padrão válido.");
    }

    private AvaliacaoCriterio avaliarG(CsvGestanteRow row, boolean dentroJanelaGestacional) {
        int peso = cfg.pesos().getOrDefault("G", 9);
        Map<String, String> exames = new LinkedHashMap<>();
        exames.put("Sífilis 1º tri", row.sifilis1Tri());
        exames.put("HIV 1º tri", row.hiv1Tri());
        exames.put("Hepatite B 1º tri", row.hepatiteB1Tri());
        exames.put("Hepatite C 1º tri", row.hepatiteC1Tri());
        List<String> faltantes = new ArrayList<>();
        for (var e : exames.entrySet()) {
            if (!"SIM".equalsIgnoreCase(safe(e.getValue()))) faltantes.add(e.getKey());
        }
        boolean concluido = dentroJanelaGestacional && faltantes.isEmpty();
        String evidencia = "sifilis1=" + safe(row.sifilis1Tri()) + "; hiv1=" + safe(row.hiv1Tri()) + "; hepB1=" + safe(row.hepatiteB1Tri()) + "; hepC1=" + safe(row.hepatiteC1Tri());
        String just = concluido ? "Todos os exames/TR do 1º trimestre com SIM." : "Pendências 1º tri: " + String.join(", ", faltantes);
        return new AvaliacaoCriterio("G", "Exames/TR 1º trimestre (Sífilis, HIV, HepB, HepC)", concluido ? StatusAvaliacao.CONCLUIDO : StatusAvaliacao.PENDENTE,
                concluido ? peso : 0, peso, evidencia, just);
    }

    private AvaliacaoCriterio avaliarH(CsvGestanteRow row, Integer igDias, boolean dentroJanelaGestacional) {
        int peso = cfg.pesos().getOrDefault("H", 9);
        String evidencia = "sifilis3=" + safe(row.sifilis3Tri()) + "; hiv3=" + safe(row.hiv3Tri()) + "; igDias=" + igDias;
        if (igDias == null || igDias < cfg.limite3oTrimestreDias()) {
            return new AvaliacaoCriterio("H", "Exames/TR 3º trimestre (Sífilis, HIV)", StatusAvaliacao.AGUARDANDO_JANELA,
                    0, peso, evidencia, "AGUARDANDO JANELA (3º TRI): IG < 196 dias.");
        }
        boolean sifOk = "SIM".equalsIgnoreCase(safe(row.sifilis3Tri()));
        boolean hivOk = "SIM".equalsIgnoreCase(safe(row.hiv3Tri()));
        if (sifOk && hivOk) {
            return new AvaliacaoCriterio("H", "Exames/TR 3º trimestre (Sífilis, HIV)", StatusAvaliacao.CONCLUIDO,
                    peso, peso, evidencia, "Sífilis e HIV do 3º trimestre com SIM.");
        }
        List<String> faltantes = new ArrayList<>();
        if (!sifOk) faltantes.add("Sífilis 3º tri");
        if (!hivOk) faltantes.add("HIV 3º tri");
        return new AvaliacaoCriterio("H", "Exames/TR 3º trimestre (Sífilis, HIV)", StatusAvaliacao.PENDENTE,
                0, peso, evidencia, "Pendências 3º tri: " + String.join(", ", faltantes));
    }

    private AvaliacaoCriterio avaliarK(CsvGestanteRow row, boolean dentroJanelaGestacional) {
        int peso = cfg.pesos().getOrDefault("K", 9);
        Integer qtd = parseInt(row.qtdAtendOdonto());
        boolean concluido = dentroJanelaGestacional && qtd != null && qtd >= 1;
        return new AvaliacaoCriterio("K", ">=1 atendimento odontológico na gestação", concluido ? StatusAvaliacao.CONCLUIDO : StatusAvaliacao.PENDENTE,
                concluido ? peso : 0, peso, "qtdAtendOdonto=" + safe(row.qtdAtendOdonto()),
                concluido ? "Atendimento odontológico registrado." : "Sem atendimento odontológico registrado.");
    }

    private String montarRastreioProfissionalJson(CsvGestanteRow row, LocalDate dum, LocalDate referencia) {
        // JSON simples sem dependência de serialização no domínio; persistência/presentation podem reserializar.
        return "{" +
                "\"ultimaConsultaPreNatal\":\"" + escape(safe(row.dataUltimaConsultaPreNatal())) + "\"," +
                "\"mesesDesdeUltimoAtendimento\":\"" + escape(safe(row.mesesDesdeUltimoAtendimento())) + "\"," +
                "\"dum\":\"" + escape(safe(row.dum())) + "\"," +
                "\"referencia\":\"" + (referencia == null ? "" : referencia) + "\"" +
                "}";
    }

    private static String escape(String s) { return s == null ? "" : s.replace("\\", "\\\\").replace("\"", "\\\""); }
    private static String safe(String s) { return s == null ? "" : s.trim(); }
    private static Integer parseInt(String s) {
        if (s == null) return null;
        String t = s.trim();
        if (t.isEmpty() || "-".equals(t)) return null;
        try { return Integer.parseInt(t); } catch (NumberFormatException e) { return null; }
    }
}
