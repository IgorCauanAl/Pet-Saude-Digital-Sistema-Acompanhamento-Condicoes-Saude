package br.gov.saude.esushelper.ingestion;

import br.gov.saude.esushelper.config.CsvConfig;
import br.gov.saude.esushelper.ingestion.model.CsvGestanteRow;
import br.gov.saude.esushelper.ingestion.model.CsvImportResult;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.Charset;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class CsvIngestionService {

    private final CsvConfig config;
    private final OffsetDetector offsetDetector;
    private final CsvLayoutValidator validator;
    private final SanitizadorLgpd sanitizadorLgpd;

    private final Pattern equipePattern;
    private final Pattern listaTematicaPattern;
    private final Pattern dataGeracaoPattern;
    private final Pattern dtpaPattern;

    public CsvIngestionService(CsvConfig config) {
        this.config = config;
        this.offsetDetector = new OffsetDetector(config);
        this.validator = new CsvLayoutValidator(config);
        this.sanitizadorLgpd = new SanitizadorLgpd();
        this.equipePattern = Pattern.compile(config.regexEquipeIne());
        this.listaTematicaPattern = Pattern.compile(config.regexListaTematica());
        this.dataGeracaoPattern = Pattern.compile(config.regexDataGeracao());
        this.dtpaPattern = Pattern.compile(config.dtpaRegex());
    }

    public CsvImportResult importar(Path arquivo) {
        return importar(arquivo, false);
    }

    public CsvImportResult importar(Path arquivo, boolean arquivoTemporario) {
        validator.validarArquivoSelecionado(arquivo.getFileName().toString());
        try {
            return importarInterno(arquivo);
        } catch (CsvIngestionException e) {
            throw e;
        } catch (Exception e) {
            throw new CsvIngestionException("Falha ao ler CSV: arquivo inválido ou corrompido.", e);
        } finally {
            if (arquivoTemporario) {
                sanitizadorLgpd.excluirArquivoTemporario(arquivo);
            }
        }
    }

    private CsvImportResult importarInterno(Path arquivo) throws IOException {
        Charset charset = Charset.forName(config.encoding());
        List<String> avisos = new ArrayList<>();

        String equipeNome = null;
        String equipeIne = null;
        String listaTematica = null;
        String dataGeracao = null;
        List<String> cabecalho = List.of();
        List<CsvGestanteRow> registros = new ArrayList<>();
        int offsetDetectado = 0;
        boolean offsetResolvido = false;
        Map<String, Integer> camposResolvidos = new LinkedHashMap<>(config.camposGestacao());

        CSVFormat format = CSVFormat.DEFAULT.builder()
                .setDelimiter(config.delimitador().charAt(0))
                .setTrim(true)
                .setIgnoreEmptyLines(false)
                .build();

        try (InputStream is = Files.newInputStream(arquivo);
             Reader reader = new InputStreamReader(is, charset);
             CSVParser parser = format.parse(reader)) {

            int lineIndex = 0;
            for (CSVRecord record : parser) {
                if (lineIndex < config.linhaCabecalhoIndice()) {
                    String rawLine = recordToRawLine(record);
                    if (equipeNome == null) {
                        Matcher m = equipePattern.matcher(rawLine);
                        if (m.find()) {
                            equipeNome = m.group(1).trim();
                            equipeIne = m.group(2).trim();
                        }
                    }
                    if (listaTematica == null) {
                        Matcher m = listaTematicaPattern.matcher(rawLine);
                        if (m.find()) {
                            listaTematica = m.group(1).trim().replaceAll(",+$", "").trim();
                        }
                    }
                    if (dataGeracao == null) {
                        Matcher m = dataGeracaoPattern.matcher(rawLine);
                        if (m.find()) {
                            dataGeracao = m.group(1).trim();
                        }
                    }
                    lineIndex++;
                    continue;
                }

                if (lineIndex == config.linhaCabecalhoIndice()) {
                    cabecalho = toList(record);
                    validator.validarMetadados(listaTematica, cabecalho);
                    camposResolvidos = HeaderIndexResolver.resolver(cabecalho, config.camposGestacao());
                    lineIndex++;
                    continue;
                }

                // data rows
                if (record.size() == 0 || isBlankRecord(record)) {
                    lineIndex++;
                    continue;
                }

                if (!offsetResolvido) {
                    offsetDetectado = offsetDetector.detectar(cabecalho, record);
                    offsetResolvido = true;
                    if (offsetDetectado != 0) {
                        avisos.add("Offset de colunas detectado dinamicamente: " + offsetDetectado + " (âncora dTpa).");
                    }
                }

                CsvGestanteRow row = mapRow(record, lineIndex, offsetDetectado, camposResolvidos);
                registros.add(row);
                lineIndex++;
            }
        }

        validator.validarMetadados(listaTematica, cabecalho);
        if (registros.isEmpty()) {
            avisos.add("Nenhum registro de dados encontrado após o cabeçalho.");
        }

        return new CsvImportResult(
                arquivo.getFileName().toString(),
                equipeNome,
                equipeIne,
                listaTematica,
                dataGeracao,
                offsetDetectado,
                cabecalho,
                registros,
                avisos
        );
    }

    private CsvGestanteRow mapRow(CSVRecord record, int linhaOrigem, int offset, Map<String, Integer> camposResolvidos) {
        Map<String, String> evidencias = new LinkedHashMap<>();
        evidencias.put("linhaOrigem", String.valueOf(linhaOrigem + 1)); // 1-based para auditoria
        evidencias.put("offsetDetectado", String.valueOf(offset));

        String dtpa = getCampo(record, camposResolvidos, "dtpa", offset);
        String consultas = getCampo(record, camposResolvidos, "qtd-consultas-pre-natal", offset);
        String consultas12 = getCampo(record, camposResolvidos, "qtd-consultas-ate-12-sem", offset);
        String odonto = getCampo(record, camposResolvidos, "qtd-atend-odonto", offset);
        String paQtd = getCampo(record, camposResolvidos, "qtd-afericoes-pa", offset);
        String pesoAltura = getCampo(record, camposResolvidos, "qtd-peso-altura-mesmo-dia", offset);
        String visitas = getCampo(record, camposResolvidos, "qtd-visitas-acs-tacs", offset);
        String telefone = getCampo(record, camposResolvidos, "telefone", offset);

        evidencias.put("dtpa", dtpa);
        evidencias.put("qtdConsultasPreNatal", consultas);
        evidencias.put("qtdConsultasAte12Sem", consultas12);
        evidencias.put("qtdAtendOdonto", odonto);
        evidencias.put("qtdAfericoesPa", paQtd);
        evidencias.put("qtdPesoAlturaMesmoDia", pesoAltura);
        evidencias.put("qtdVisitasAcsTacs", visitas);
        evidencias.put("telefone-celular", telefone);

        return new CsvGestanteRow(
                linhaOrigem + 1,
                getCampo(record, camposResolvidos, "nome", offset),
                getCampo(record, camposResolvidos, "cpf", offset),
                getCampo(record, camposResolvidos, "cns", offset),
                getCampo(record, camposResolvidos, "data-nascimento", offset),
                getCampo(record, camposResolvidos, "microarea", offset),
                getCampo(record, camposResolvidos, "meses-desde-ultimo-atendimento", offset),
                getCampo(record, camposResolvidos, "pa", offset),
                getCampo(record, camposResolvidos, "risco-gestacional", offset),
                getCampo(record, camposResolvidos, "dum", offset),
                getCampo(record, camposResolvidos, "dpp", offset),
                consultas,
                consultas12,
                getCampo(record, camposResolvidos, "data-ultima-consulta-pre-natal", offset),
                dtpa,
                odonto,
                paQtd,
                pesoAltura,
                getCampo(record, camposResolvidos, "sifilis-1-tri", offset),
                getCampo(record, camposResolvidos, "hiv-1-tri", offset),
                getCampo(record, camposResolvidos, "hepatite-b-1-tri", offset),
                getCampo(record, camposResolvidos, "hepatite-c-1-tri", offset),
                getCampo(record, camposResolvidos, "sifilis-3-tri", offset),
                getCampo(record, camposResolvidos, "hiv-3-tri", offset),
                visitas,
                Collections.unmodifiableMap(evidencias)
        );
    }

    private String getCampo(CSVRecord record, Map<String, Integer> campos, String chave, int offset) {
        Integer idx = campos.get(chave);
        if (idx == null) {
            return "";
        }
        // Índices resolvidos pelo nome do cabeçalho são índices-base (alinhados ao cabeçalho).
        // O offset dinâmico pode deslocar valores em algumas exportações (vírgulas decimais não escapadas),
        // mas em outras o cabeçalho já está alinhado. Escolhemos o candidato que bate com o tipo esperado.
        String v0 = OffsetDetector.safeGet(record, idx);
        String v1 = offsetDetector.valorComOffset(record, idx, offset);
        if (offset == 0 || v0.equals(v1)) {
            return v0;
        }
        return escolherMelhorValor(chave, v0, v1, record, campos, offset);
    }

    private String escolherMelhorValor(String chave, String v0, String v1, CSVRecord record, Map<String, Integer> campos, int offset) {
        // Heurística: se DUM está alinhada ao cabeçalho (v0 é data) mas o offset global foi detectado pela dTpa,
        // o arquivo tem deslocamento "misto" (ex.: exportação real). Nesses casos, em empate de tipo, preferir v0.
        // Se DUM só fica válida com offset (fixture legada), o arquivo é uniformemente deslocado: preferir v1.
        boolean preferirOffsetEmEmpate = offsetPreferidoParaEmpate(record, campos, offset);
        return switch (chave) {
            case "dum", "dpp", "data-nascimento", "data-ultima-consulta-pre-natal" -> escolherData(v0, v1);
            case "dtpa" -> escolherDtpa(v0, v1);
            case "qtd-consultas-pre-natal", "qtd-consultas-ate-12-sem", "qtd-atend-odonto",
                 "qtd-afericoes-pa", "qtd-peso-altura-mesmo-dia", "qtd-visitas-acs-tacs",
                 "ig-dum-semanas", "ig-dum-dias" -> escolherInteiro(v0, v1, preferirOffsetEmEmpate);
            case "sifilis-1-tri", "hiv-1-tri", "hepatite-b-1-tri", "hepatite-c-1-tri",
                 "sifilis-3-tri", "hiv-3-tri" -> escolherSimNao(v0, v1, preferirOffsetEmEmpate);
            default -> preferirNaoVazio(v0, v1);
        };
    }

    private boolean offsetPreferidoParaEmpate(CSVRecord record, Map<String, Integer> campos, int offset) {
        Integer idxDum = campos.get("dum");
        if (idxDum == null) return true;
        String dum0 = OffsetDetector.safeGet(record, idxDum);
        String dum1 = offsetDetector.valorComOffset(record, idxDum, offset);
        boolean dum0Data = pareceData(dum0);
        boolean dum1Data = pareceData(dum1);
        if (dum1Data && !dum0Data) return true;   // fixture: DUM só válida com offset
        if (dum0Data && !dum1Data) return false;  // real: DUM válida alinhada ao cabeçalho
        // ambos/neither: usa o sinal da dTpa (âncora)
        Integer idxDtpa = campos.get("dtpa");
        if (idxDtpa != null) {
            String dtpa0 = OffsetDetector.safeGet(record, idxDtpa);
            String dtpa1 = offsetDetector.valorComOffset(record, idxDtpa, offset);
            boolean p0 = pareceDtpa(dtpa0);
            boolean p1 = pareceDtpa(dtpa1);
            if (p1 && !p0) return true;
            if (p0 && !p1) return false;
        }
        return true;
    }

    private static String escolherData(String v0, String v1) {
        boolean d0 = pareceData(v0);
        boolean d1 = pareceData(v1);
        if (d0 && !d1) return v0;
        if (d1 && !d0) return v1;
        if (d0) return v0; // ambos datas: prefere alinhado ao cabeçalho
        return preferirNaoVazio(v0, v1);
    }

    private String escolherDtpa(String v0, String v1) {
        boolean d0 = pareceDtpa(v0);
        boolean d1 = pareceDtpa(v1);
        if (d1 && !d0) return v1; // âncora de offset é a dTpa
        if (d0 && !d1) return v0;
        if (d1) return v1;
        return preferirNaoVazio(v0, v1);
    }

    private static String escolherInteiro(String v0, String v1, boolean preferirOffsetEmEmpate) {
        boolean c0 = pareceInteiroConcreto(v0);
        boolean c1 = pareceInteiroConcreto(v1);
        if (c0 && !c1) return v0;
        if (c1 && !c0) return v1;
        if (c0 && c1) return preferirOffsetEmEmpate ? v1 : v0;
        boolean t0 = pareceInteiroOuVazio(v0);
        boolean t1 = pareceInteiroOuVazio(v1);
        if (t0 && !t1) return v0;
        if (t1 && !t0) return v1;
        return preferirNaoVazio(v0, v1);
    }

    private static String escolherSimNao(String v0, String v1, boolean preferirOffsetEmEmpate) {
        boolean s0 = pareceSimNao(v0);
        boolean s1 = pareceSimNao(v1);
        if (s0 && !s1) return v0;
        if (s1 && !s0) return v1;
        if (s0 && s1) return preferirOffsetEmEmpate ? v1 : v0;
        return preferirNaoVazio(v0, v1);
    }

    private static boolean pareceData(String v) {
        if (v == null) return false;
        String t = v.trim();
        return t.matches("\\d{4}-\\d{2}-\\d{2}") || t.matches("\\d{2}/\\d{2}/\\d{4}");
    }

    private boolean pareceDtpa(String v) {
        if (v == null) return false;
        String t = v.trim();
        if (t.isEmpty() || "-".equals(t)) return false;
        return dtpaPattern.matcher(t).matches();
    }

    private static boolean pareceInteiroConcreto(String v) {
        if (v == null) return false;
        String t = v.trim();
        if (t.isEmpty() || "-".equals(t)) return false;
        if ("NAO_SE_APLICA".equalsIgnoreCase(t) || "SIM".equalsIgnoreCase(t) || "NAO".equalsIgnoreCase(t) || "NÃO".equalsIgnoreCase(t)) return true;
        return t.matches("\\d+");
    }

    private static boolean pareceInteiroOuVazio(String v) {
        if (v == null) return false;
        String t = v.trim();
        return t.isEmpty() || "-".equals(t) || pareceInteiroConcreto(t);
    }

    private static boolean pareceSimNao(String v) {
        if (v == null) return false;
        String t = v.trim();
        if (t.isEmpty() || "-".equals(t)) return false;
        return "SIM".equalsIgnoreCase(t) || "NAO".equalsIgnoreCase(t) || "NÃO".equalsIgnoreCase(t) || "NAO_SE_APLICA".equalsIgnoreCase(t);
    }

    private static String preferirNaoVazio(String v0, String v1) {
        boolean e0 = v0 == null || v0.isBlank() || "-".equals(v0.trim());
        boolean e1 = v1 == null || v1.isBlank() || "-".equals(v1.trim());
        if (e0 && !e1) return v1;
        return v0;
    }

    private static List<String> toList(CSVRecord record) {
        List<String> list = new ArrayList<>(record.size());
        for (int i = 0; i < record.size(); i++) {
            list.add(OffsetDetector.safeGet(record, i));
        }
        return list;
    }

    private static boolean isBlankRecord(CSVRecord record) {
        for (int i = 0; i < record.size(); i++) {
            if (!OffsetDetector.safeGet(record, i).isBlank()) {
                return false;
            }
        }
        return true;
    }

    private static String recordToRawLine(CSVRecord record) {
        // Reconstitui linha simples para matching de metadados.
        List<String> parts = new ArrayList<>(record.size());
        for (int i = 0; i < record.size(); i++) {
            parts.add(OffsetDetector.safeGet(record, i));
        }
        return String.join(",", parts);
    }
}
