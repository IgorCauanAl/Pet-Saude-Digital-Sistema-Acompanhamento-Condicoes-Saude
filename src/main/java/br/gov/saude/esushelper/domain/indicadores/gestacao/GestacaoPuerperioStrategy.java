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

    /** Reavalia uma gestante aplicando overrides manuais (complemento/correção do CSV). */
    public GestanteAvaliacao reavaliarComOverrides(GestanteAvaliacao base, GestanteManualOverrides o, LocalDate referencia) {
        if (base == null) return null;
        if (o == null) o = GestanteManualOverrides.vazio();
        LocalDate ref = referencia != null ? referencia : LocalDate.now();
        String tipoEquipe = base.tipoEquipe();

        String dumStr = preferir(o.dum(), base.dum());
        String dppStr = preferir(o.dpp(), base.dpp());
        String dtpa = preferir(o.dtpa(), base.dtpa());
        String sif1 = preferir(o.sifilis1Tri(), base.sifilis1Tri());
        String hiv1 = preferir(o.hiv1Tri(), base.hiv1Tri());
        String hepB = preferir(o.hepB1Tri(), base.hepB1Tri());
        String hepC = preferir(o.hepC1Tri(), base.hepC1Tri());
        String sif3 = preferir(o.sifilis3Tri(), base.sifilis3Tri());
        String hiv3 = preferir(o.hiv3Tri(), base.hiv3Tri());

        String qtdCons = preferir(o.qtdConsultasPreNatal(), base.qtdConsultasPreNatal());
        String qtdAte12 = preferir(o.qtdConsultasAte12Sem(), base.qtdConsultasAte12Sem());
        String data1a = preferir(o.dataPrimeiraConsulta(), base.dataUltimaConsultaPreNatal());
        String qtdPa = preferir(o.qtdAfericoesPa(), base.qtdAfericoesPa());
        String qtdPesoAlt = preferir(o.qtdPesoAlturaMesmoDia(), base.qtdPesoAlturaMesmoDia());
        String qtdVis = preferir(o.qtdVisitasAcsTacs(), base.qtdVisitasAcsTacs());
        String qtdOdonto = preferir(o.qtdAtendOdonto(), base.qtdAtendOdonto());

        LocalDate dum = calc.parseDataFlexivel(dumStr);
        Integer igDias = calc.calcularDias(dum, ref);
        Integer igSemanas = calc.calcularSemanas(igDias);
        boolean dumInvalida = dum == null || igDias == null || igDias < 0;
        boolean dumFutura = dum != null && dum.isAfter(ref);

        List<String> alertas = new ArrayList<>();
        StatusCicloGestacao statusCiclo = resolverStatusCiclo(igDias, igSemanas, base.mesesDesdeUltimoAtendimento(), dumInvalida || dumFutura, alertas);
        boolean elegivelPontuacaoAtiva = !dumInvalida && !dumFutura && igDias != null && igDias <= cfg.janelaGestacaoDias() && igDias <= cfg.janelaHistoricoDias();

        // Fonte efetiva (rastreabilidade C3/limitação de registro)
        List<String> fontes = new ArrayList<>();
        marcarFonte(fontes, "DUM", o.dum(), base.dum());
        marcarFonte(fontes, "DPP", o.dpp(), base.dpp());
        marcarFonte(fontes, "dTpa", o.dtpa(), base.dtpa());
        marcarFonte(fontes, "Consultas pré-natal", o.qtdConsultasPreNatal(), base.qtdConsultasPreNatal());
        marcarFonte(fontes, "Consultas até 12 sem", o.qtdConsultasAte12Sem(), base.qtdConsultasAte12Sem());
        marcarFonte(fontes, "1ª consulta (data)", o.dataPrimeiraConsulta(), base.dataUltimaConsultaPreNatal());
        marcarFonte(fontes, "PA (aferições)", o.qtdAfericoesPa(), base.qtdAfericoesPa());
        marcarFonte(fontes, "Peso+altura", o.qtdPesoAlturaMesmoDia(), base.qtdPesoAlturaMesmoDia());
        marcarFonte(fontes, "Visitas ACS", o.qtdVisitasAcsTacs(), base.qtdVisitasAcsTacs());
        marcarFonte(fontes, "Odonto", o.qtdAtendOdonto(), base.qtdAtendOdonto());
        marcarFonte(fontes, "Sífilis 1º tri", o.sifilis1Tri(), base.sifilis1Tri());
        marcarFonte(fontes, "HIV 1º tri", o.hiv1Tri(), base.hiv1Tri());
        marcarFonte(fontes, "HepB 1º tri", o.hepB1Tri(), base.hepB1Tri());
        marcarFonte(fontes, "HepC 1º tri", o.hepC1Tri(), base.hepC1Tri());
        marcarFonte(fontes, "Sífilis 3º tri", o.sifilis3Tri(), base.sifilis3Tri());
        marcarFonte(fontes, "HIV 3º tri", o.hiv3Tri(), base.hiv3Tri());
        if (!fontes.isEmpty()) {
            alertas.add("Fonte efetiva: " + String.join("; ", fontes) + " (manual complementa CSV/e-SUS).");
        }

        List<AvaliacaoCriterio> criterios = new ArrayList<>();
        if (!dumInvalida && !dumFutura && igDias != null && igDias <= cfg.janelaHistoricoDias()) {
            boolean dentroJanelaGestacional = igDias <= cfg.janelaGestacaoDias();
            criterios.add(avaliarA(qtdAte12, data1a, igDias, dentroJanelaGestacional));
            criterios.add(avaliarB(qtdCons, dentroJanelaGestacional));
            criterios.add(avaliarC(qtdPa, dentroJanelaGestacional));
            criterios.add(avaliarD(qtdPesoAlt, dentroJanelaGestacional));
            criterios.add(avaliarE(qtdVis, qtdAte12, tipoEquipe));
            criterios.add(avaliarF(dtpa, dum, dentroJanelaGestacional));
            criterios.add(avaliarG(sif1, hiv1, hepB, hepC, dentroJanelaGestacional));
            criterios.add(avaliarH(sif3, hiv3, igDias));
            criterios.add(avaliarK(qtdOdonto, dentroJanelaGestacional));
        } else if (dumFutura || dumInvalida) {
            alertas.add("DUM inválida/futura: registro não elegível para cálculo de IG/práticas.");
        }

        int pontuacaoObtida = criterios.stream().mapToInt(AvaliacaoCriterio::pontosObtidos).sum();
        int pontuacaoMaxima = criterios.stream()
                .filter(c -> c.statusAvaliacao() != StatusAvaliacao.NAO_SE_APLICA && c.statusAvaliacao() != StatusAvaliacao.AGUARDANDO_JANELA)
                .mapToInt(AvaliacaoCriterio::pontosPossiveis).sum();
        boolean avaliavel = pontuacaoMaxima > 0;
        double percentual = avaliavel ? (pontuacaoObtida * 100.0 / pontuacaoMaxima) : 0.0;
        ClassificacaoDesempenho classificacao = ClassificacaoDesempenho.porPercentual(percentual, avaliavel);

        String rastreioJson = montarRastreioProfissionalJson(data1a, base.mesesDesdeUltimoAtendimento(), dumStr, ref);

        return new GestanteAvaliacao(
                base.nome(), base.cpf(), base.cns(), base.dataNascimento(), base.telefone(), base.microarea(),
                dumStr, dppStr, igDias, igSemanas, base.riscoGestacional(),
                statusCiclo, tipoEquipe, elegivelPontuacaoAtiva,
                pontuacaoObtida, pontuacaoMaxima, percentual, classificacao,
                rastreioJson,
                dtpa, sif1, hiv1, hepB, hepC, sif3, hiv3,
                qtdCons, qtdAte12, data1a,
                qtdPa, qtdPesoAlt, qtdVis, qtdOdonto,
                base.mesesDesdeUltimoAtendimento(),
                criterios, alertas
        );
    }

    private static String preferir(String manual, String automatico) {
        return (manual != null && !manual.isBlank()) ? manual.trim() : (automatico == null ? "" : automatico);
    }

    private static void marcarFonte(List<String> fontes, String campo, String manual, String automatico) {
        if (manual != null && !manual.isBlank()) {
            fontes.add(campo + "=MANUAL");
        } else if (automatico != null && !automatico.isBlank() && !"-".equals(automatico.trim())) {
            // automático presente: não polui o alerta; a ausência total já aparece como pendência
        } else {
            fontes.add(campo + "=SEM EVIDÊNCIA (CSV/manual)");
        }
    }

    /** Avaliação automática (CSV) - visível para reavaliação/auditoria em testes e na camada de apresentação. */
    public GestanteAvaliacao avaliar(CsvGestanteRow row, LocalDate referencia, String tipoEquipe) {
        return avaliarGestante(row, referencia, tipoEquipe);
    }

    private GestanteAvaliacao avaliarGestante(CsvGestanteRow row, LocalDate referencia, String tipoEquipe) {
        LocalDate dum = calc.parseDataFlexivel(row.dum());
        Integer igDias = calc.calcularDias(dum, referencia);
        Integer igSemanas = calc.calcularSemanas(igDias);
        boolean dumInvalida = dum == null || igDias == null || igDias < 0;
        boolean dumFutura = dum != null && dum.isAfter(referencia);

        List<String> alertas = new ArrayList<>();
        StatusCicloGestacao statusCiclo = resolverStatusCiclo(igDias, igSemanas, row.mesesDesdeUltimoAtendimento(), dumInvalida || dumFutura, alertas);
        boolean elegivelPontuacaoAtiva = !dumInvalida && !dumFutura && igDias != null && igDias <= cfg.janelaGestacaoDias() && igDias <= cfg.janelaHistoricoDias();

        List<AvaliacaoCriterio> criterios = new ArrayList<>();
        if (!dumInvalida && !dumFutura && igDias != null && igDias <= cfg.janelaHistoricoDias()) {
            boolean dentroJanelaGestacional = igDias <= cfg.janelaGestacaoDias();
            criterios.add(avaliarA(row.qtdConsultasAte12Sem(), row.dataUltimaConsultaPreNatal(), igDias, dentroJanelaGestacional));
            criterios.add(avaliarB(row.qtdConsultasPreNatal(), dentroJanelaGestacional));
            criterios.add(avaliarC(row.qtdAfericoesPa(), dentroJanelaGestacional));
            criterios.add(avaliarD(row.qtdPesoAlturaMesmoDia(), dentroJanelaGestacional));
            criterios.add(avaliarE(row.qtdVisitasAcsTacs(), row.qtdConsultasAte12Sem(), tipoEquipe));
            criterios.add(avaliarF(row.dtpa(), dum, dentroJanelaGestacional));
            criterios.add(avaliarG(row.sifilis1Tri(), row.hiv1Tri(), row.hepatiteB1Tri(), row.hepatiteC1Tri(), dentroJanelaGestacional));
            criterios.add(avaliarH(row.sifilis3Tri(), row.hiv3Tri(), igDias));
            criterios.add(avaliarK(row.qtdAtendOdonto(), dentroJanelaGestacional));
        } else if (dumFutura || dumInvalida) {
            alertas.add("DUM inválida/futura: registro não elegível para cálculo de IG/práticas.");
        }

        int pontuacaoObtida = criterios.stream().mapToInt(AvaliacaoCriterio::pontosObtidos).sum();
        int pontuacaoMaxima = criterios.stream()
                .filter(c -> c.statusAvaliacao() != StatusAvaliacao.NAO_SE_APLICA && c.statusAvaliacao() != StatusAvaliacao.AGUARDANDO_JANELA)
                .mapToInt(AvaliacaoCriterio::pontosPossiveis).sum();
        boolean avaliavel = pontuacaoMaxima > 0;
        double percentual = avaliavel ? (pontuacaoObtida * 100.0 / pontuacaoMaxima) : 0.0;
        ClassificacaoDesempenho classificacao = ClassificacaoDesempenho.porPercentual(percentual, avaliavel);

        String rastreioJson = montarRastreioProfissionalJson(row.dataUltimaConsultaPreNatal(), row.mesesDesdeUltimoAtendimento(), row.dum(), referencia);

        return new GestanteAvaliacao(
                row.nome(), row.cpf(), row.cns(), row.dataNascimento(), row.evidenciasBrutas().getOrDefault("telefone-celular", ""), row.microarea(),
                row.dum(), row.dpp(), igDias, igSemanas, row.riscoGestacional(),
                statusCiclo, tipoEquipe, elegivelPontuacaoAtiva,
                pontuacaoObtida, pontuacaoMaxima, percentual, classificacao,
                rastreioJson,
                row.dtpa(), row.sifilis1Tri(), row.hiv1Tri(), row.hepatiteB1Tri(), row.hepatiteC1Tri(), row.sifilis3Tri(), row.hiv3Tri(),
                row.qtdConsultasPreNatal(), row.qtdConsultasAte12Sem(), row.dataUltimaConsultaPreNatal(),
                row.qtdAfericoesPa(), row.qtdPesoAlturaMesmoDia(), row.qtdVisitasAcsTacs(), row.qtdAtendOdonto(),
                row.mesesDesdeUltimoAtendimento(),
                criterios, alertas
        );
    }

    private StatusCicloGestacao resolverStatusCiclo(Integer igDias, Integer igSemanas, String mesesDesdeUltimoAtendimento, boolean dumInvalidaOuFutura, List<String> alertas) {
        if (dumInvalidaOuFutura || igDias == null || igSemanas == null) return StatusCicloGestacao.CICLO_ENCERRADO;
        if (igDias > cfg.janelaHistoricoDias()) {
            return StatusCicloGestacao.CICLO_ENCERRADO;
        }
        boolean alertaAbandono = igSemanas > cfg.alertaAbandonoIgSemanasMin()
                && diasSemContato(mesesDesdeUltimoAtendimento) > cfg.alertaAbandonoDiasSemContato();
        if (alertaAbandono) {
            alertas.add("POSSÍVEL ABORTO / MUDANÇA / ABANDONO");
            return StatusCicloGestacao.POSSIVEL_ABORTO_ABANDONO;
        }
        if (igDias > cfg.janelaGestacaoDias()) return StatusCicloGestacao.CICLO_ENCERRADO;
        return StatusCicloGestacao.GESTANTE_ATIVA;
    }

    private int diasSemContato(String mesesDesdeUltimoAtendimento) {
        // Usa campo "meses desde o último atendimento" quando disponível como proxy simples; se vazio, considera 0.
        // RF02 exige ausência simultânea de consulta med/enf e visita ACS: aproximação conservadora baseada no campo disponível.
        Integer meses = parseInt(mesesDesdeUltimoAtendimento);
        if (meses != null) return meses * 30;
        return 0;
    }

    private AvaliacaoCriterio avaliarA(String qtdConsultasAte12Sem, String dataUltimaConsultaPreNatal, Integer igDias, boolean dentroJanelaGestacional) {
        int peso = cfg.pesos().getOrDefault("A", 10);
        Integer qtdAte12 = parseInt(qtdConsultasAte12Sem);
        // Regra: >=1 consulta até 12ª semana (<=84 dias). Usamos qtdConsultasAte12Sem como evidência principal.
        boolean concluido = dentroJanelaGestacional && qtdAte12 != null && qtdAte12 >= 1 && igDias != null;
        String evidencia = "qtdConsultasAte12Sem=" + safe(qtdConsultasAte12Sem) + "; dataUltimaConsultaPreNatal=" + safe(dataUltimaConsultaPreNatal);
        String just = concluido ? "Consulta médico/enfermeiro registrada até 12ª semana (<=84 dias)." : "Não há evidência de consulta até 12ª semana (<=84 dias).";
        return new AvaliacaoCriterio("A", "Captação precoce (1ª consulta até 12ª semana)", concluido ? StatusAvaliacao.CONCLUIDO : StatusAvaliacao.PENDENTE,
                concluido ? peso : 0, peso, evidencia, just);
    }

    private AvaliacaoCriterio avaliarB(String qtdConsultasPreNatal, boolean dentroJanelaGestacional) {
        int peso = cfg.pesos().getOrDefault("B", 9);
        Integer qtd = parseInt(qtdConsultasPreNatal);
        boolean concluido = dentroJanelaGestacional && qtd != null && qtd >= cfg.consultasMinimas();
        return new AvaliacaoCriterio("B", ">=7 consultas de pré-natal (médico/enfermeiro)", concluido ? StatusAvaliacao.CONCLUIDO : StatusAvaliacao.PENDENTE,
                concluido ? peso : 0, peso, "qtdConsultasPreNatal=" + safe(qtdConsultasPreNatal),
                concluido ? "Total de consultas >= " + cfg.consultasMinimas() + "." : "Total de consultas < " + cfg.consultasMinimas() + " ou ausente.");
    }

    private AvaliacaoCriterio avaliarC(String qtdAfericoesPa, boolean dentroJanelaGestacional) {
        int peso = cfg.pesos().getOrDefault("C", 9);
        Integer qtd = parseInt(qtdAfericoesPa);
        boolean concluido = dentroJanelaGestacional && qtd != null && qtd >= cfg.paMinimas();
        return new AvaliacaoCriterio("C", ">=7 aferições de Pressão Arterial", concluido ? StatusAvaliacao.CONCLUIDO : StatusAvaliacao.PENDENTE,
                concluido ? peso : 0, peso, "qtdAfericoesPa=" + safe(qtdAfericoesPa),
                concluido ? "Aferições de PA >= " + cfg.paMinimas() + "." : "Aferições de PA < " + cfg.paMinimas() + " ou ausente.");
    }

    private AvaliacaoCriterio avaliarD(String qtdPesoAlturaMesmoDia, boolean dentroJanelaGestacional) {
        int peso = cfg.pesos().getOrDefault("D", 9);
        Integer qtd = parseInt(qtdPesoAlturaMesmoDia);
        boolean concluido = dentroJanelaGestacional && qtd != null && qtd >= cfg.pesoAlturaMinimos();
        return new AvaliacaoCriterio("D", ">=7 registros simultâneos de peso e altura", concluido ? StatusAvaliacao.CONCLUIDO : StatusAvaliacao.PENDENTE,
                concluido ? peso : 0, peso, "qtdPesoAlturaMesmoDia=" + safe(qtdPesoAlturaMesmoDia),
                concluido ? "Peso+altura no mesmo dia >= " + cfg.pesoAlturaMinimos() + "." : "Peso+altura no mesmo dia < " + cfg.pesoAlturaMinimos() + " ou ausente.");
    }

    private AvaliacaoCriterio avaliarE(String qtdVisitasAcsTacs, String qtdConsultasAte12Sem, String tipoEquipe) {
        int peso = cfg.pesos().getOrDefault("E", 9);
        if ("eAP_76".equalsIgnoreCase(tipoEquipe)) {
            return new AvaliacaoCriterio("E", ">=3 visitas domiciliares ACS/TACS", StatusAvaliacao.NAO_SE_APLICA,
                    0, 0, "qtdVisitasAcsTacs=" + safe(qtdVisitasAcsTacs) + "; tipoEquipe=" + tipoEquipe,
                    "Prática E não se aplica para equipe eAP (76).");
        }
        Integer qtd = parseInt(qtdVisitasAcsTacs);
        boolean praticaAConcluida = parseInt(qtdConsultasAte12Sem) != null && parseInt(qtdConsultasAte12Sem) >= 1;
        boolean captacaoTardia = !praticaAConcluida;
        boolean visitaMuitoAntiga = false; // sem data individual de visita no CSV base
        if (qtd != null && qtd >= cfg.visitasAcsMinimas()) {
            if (praticaAConcluida && !visitaMuitoAntiga) {
                return new AvaliacaoCriterio("E", ">=3 visitas domiciliares ACS/TACS", StatusAvaliacao.CONCLUIDO,
                        peso, peso, "qtdVisitasAcsTacs=" + safe(qtdVisitasAcsTacs), "Visitas >=3 e captação precoce concluída (CONCLUIDO).");
            }
            String motivo = captacaoTardia ? "captação tardia (Prática A não concluída)" : "visita muito antiga/inconsistente";
            return new AvaliacaoCriterio("E", ">=3 visitas domiciliares ACS/TACS", StatusAvaliacao.ATENCAO_REVISAR,
                    0, peso, "qtdVisitasAcsTacs=" + safe(qtdVisitasAcsTacs),
                    "ATENÇÃO / REVISAR PRONTUÁRIO: visitas >=3, porém " + motivo + ".");
        }
        return new AvaliacaoCriterio("E", ">=3 visitas domiciliares ACS/TACS", StatusAvaliacao.PENDENTE,
                0, peso, "qtdVisitasAcsTacs=" + safe(qtdVisitasAcsTacs), "Visitas ACS/TACS < 3 ou ausente.");
    }

    private AvaliacaoCriterio avaliarF(String dtpa, LocalDate dum, boolean dentroJanelaGestacional) {
        int peso = cfg.pesos().getOrDefault("F", 9);
        String bruto = safe(dtpa);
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
        // Aceita data simples informada manualmente (dd/MM/aaaa ou aaaa-MM-dd)
        LocalDate dataDoseManual = calc.parseDataFlexivel(bruto);
        if (dataDoseManual != null) {
            Integer igDose = calc.calcularDias(dum, dataDoseManual);
            if (igDose != null && igDose >= cfg.dtpaIgMinDias() && igDose <= cfg.dtpaIgMaxDias()) {
                return new AvaliacaoCriterio("F", "Vacina dTpa aplicada na janela gestacional", StatusAvaliacao.CONCLUIDO, peso, peso,
                        "dtpa=" + bruto, "dTpa (data informada) válida com IG na aplicação = " + igDose + " dias (janela " + cfg.dtpaIgMinDias() + "-" + cfg.dtpaIgMaxDias() + ").");
            }
            return new AvaliacaoCriterio("F", "Vacina dTpa aplicada na janela gestacional", StatusAvaliacao.PENDENTE, 0, peso,
                    "dtpa=" + bruto, "dTpa fora da janela. IG na aplicação=" + (igDose == null ? "inválida" : igDose + " dias") + " (esperado " + cfg.dtpaIgMinDias() + "-" + cfg.dtpaIgMaxDias() + ").");
        }
        return new AvaliacaoCriterio("F", "Vacina dTpa aplicada na janela gestacional", StatusAvaliacao.PENDENTE, 0, peso,
                "dtpa=" + bruto, "Dose de dTpa não encontrada/sem padrão válido.");
    }

    private AvaliacaoCriterio avaliarG(String sifilis1Tri, String hiv1Tri, String hepB1Tri, String hepC1Tri, boolean dentroJanelaGestacional) {
        int peso = cfg.pesos().getOrDefault("G", 9);
        Map<String, String> exames = new LinkedHashMap<>();
        exames.put("Sífilis 1º tri", sifilis1Tri);
        exames.put("HIV 1º tri", hiv1Tri);
        exames.put("Hepatite B 1º tri", hepB1Tri);
        exames.put("Hepatite C 1º tri", hepC1Tri);
        List<String> faltantes = new ArrayList<>();
        for (var e : exames.entrySet()) {
            if (!"SIM".equalsIgnoreCase(safe(e.getValue()))) faltantes.add(e.getKey());
        }
        boolean concluido = dentroJanelaGestacional && faltantes.isEmpty();
        String evidencia = "sifilis1=" + safe(sifilis1Tri) + "; hiv1=" + safe(hiv1Tri) + "; hepB1=" + safe(hepB1Tri) + "; hepC1=" + safe(hepC1Tri);
        String just = concluido ? "Todos os exames/TR do 1º trimestre com SIM." : "Pendências 1º tri: " + String.join(", ", faltantes);
        return new AvaliacaoCriterio("G", "Exames/TR 1º trimestre (Sífilis, HIV, HepB, HepC)", concluido ? StatusAvaliacao.CONCLUIDO : StatusAvaliacao.PENDENTE,
                concluido ? peso : 0, peso, evidencia, just);
    }

    private AvaliacaoCriterio avaliarH(String sifilis3Tri, String hiv3Tri, Integer igDias) {
        int peso = cfg.pesos().getOrDefault("H", 9);
        String evidencia = "sifilis3=" + safe(sifilis3Tri) + "; hiv3=" + safe(hiv3Tri) + "; igDias=" + igDias;
        if (igDias == null || igDias < cfg.limite3oTrimestreDias()) {
            return new AvaliacaoCriterio("H", "Exames/TR 3º trimestre (Sífilis, HIV)", StatusAvaliacao.AGUARDANDO_JANELA,
                    0, peso, evidencia, "AGUARDANDO JANELA (3º TRI): IG < 196 dias.");
        }
        boolean sifOk = "SIM".equalsIgnoreCase(safe(sifilis3Tri));
        boolean hivOk = "SIM".equalsIgnoreCase(safe(hiv3Tri));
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

    private AvaliacaoCriterio avaliarK(String qtdAtendOdonto, boolean dentroJanelaGestacional) {
        int peso = cfg.pesos().getOrDefault("K", 9);
        Integer qtd = parseInt(qtdAtendOdonto);
        boolean concluido = dentroJanelaGestacional && qtd != null && qtd >= 1;
        return new AvaliacaoCriterio("K", ">=1 atendimento odontológico na gestação", concluido ? StatusAvaliacao.CONCLUIDO : StatusAvaliacao.PENDENTE,
                concluido ? peso : 0, peso, "qtdAtendOdonto=" + safe(qtdAtendOdonto),
                concluido ? "Atendimento odontológico registrado." : "Sem atendimento odontológico registrado.");
    }

    private String montarRastreioProfissionalJson(String dataUltimaConsultaPreNatal, String mesesDesdeUltimoAtendimento, String dum, LocalDate referencia) {
        // JSON simples sem dependência de serialização no domínio; persistência/presentation podem reserializar.
        return "{" +
                "\"ultimaConsultaPreNatal\":\"" + escape(safe(dataUltimaConsultaPreNatal)) + "\"," +
                "\"mesesDesdeUltimoAtendimento\":\"" + escape(safe(mesesDesdeUltimoAtendimento)) + "\"," +
                "\"dum\":\"" + escape(safe(dum)) + "\"," +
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
