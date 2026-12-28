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

    public CsvIngestionService(CsvConfig config) {
        this.config = config;
        this.offsetDetector = new OffsetDetector(config);
        this.validator = new CsvLayoutValidator(config);
        this.sanitizadorLgpd = new SanitizadorLgpd();
        this.equipePattern = Pattern.compile(config.regexEquipeIne());
        this.listaTematicaPattern = Pattern.compile(config.regexListaTematica());
        this.dataGeracaoPattern = Pattern.compile(config.regexDataGeracao());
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
        // O offset dinâmico (deslocamento por vírgulas decimais) continua sendo aplicado pelo OffsetDetector.
        return offsetDetector.valorComOffset(record, idx, offset);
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
