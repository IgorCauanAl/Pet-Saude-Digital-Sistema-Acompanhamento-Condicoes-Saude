package br.gov.saude.esushelper.ingestion;

import br.gov.saude.esushelper.config.CsvConfig;
import org.apache.commons.csv.CSVRecord;

import java.util.List;
import java.util.regex.Pattern;

public final class OffsetDetector {

    private final Pattern dtpaPattern;
    private final int ancoraColunaDtpaCabecalho;
    private final boolean detectarOffset;

    public OffsetDetector(CsvConfig config) {
        this.dtpaPattern = Pattern.compile(config.dtpaRegex());
        this.ancoraColunaDtpaCabecalho = config.ancoraColunaDtpaCabecalho();
        this.detectarOffset = config.detectarOffsetDtpa();
    }

    /**
     * Detecta o deslocamento de colunas causado por vírgulas decimais não escapadas
     * (ex.: peso/altura "86,20") ancorando pela coluna dTpa.
     *
     * @return offset (ex.: 0 ou +2). Se não detectar, retorna 0.
     */
    public int detectar(List<String> header, CSVRecord dataRecord) {
        if (!detectarOffset || dataRecord == null) {
            return 0;
        }
        // Procura a dTpa no registro de dados e compara com posição esperada do cabeçalho.
        for (int i = 0; i < dataRecord.size(); i++) {
            String value = safeGet(dataRecord, i);
            if (dtpaPattern.matcher(value).matches() || "-".equals(value.trim())) {
                // Candidato: valor parece dTpa (data) ou "-" (ausente). Confirmar contexto.
                if (dtpaPattern.matcher(value).matches()) {
                    return i - ancoraColunaDtpaCabecalho;
                }
            }
        }
        // fallback: procura especificamente por padrão de data dTpa
        for (int i = 0; i < dataRecord.size(); i++) {
            String value = safeGet(dataRecord, i);
            if (dtpaPattern.matcher(value).matches()) {
                return i - ancoraColunaDtpaCabecalho;
            }
        }
        return 0;
    }

    public int indiceReal(int indiceCabecalho, int offset) {
        // Regra P04: após coluna 28, aplicar offset dinâmico.
        if (indiceCabecalho > 28) {
            return indiceCabecalho + offset;
        }
        return indiceCabecalho;
    }

    public String valorComOffset(CSVRecord record, int indiceCabecalho, int offset) {
        int real = indiceReal(indiceCabecalho, offset);
        return safeGet(record, real);
    }

    public static String safeGet(CSVRecord record, int index) {
        if (record == null || index < 0 || index >= record.size()) {
            return "";
        }
        String v = record.get(index);
        return v == null ? "" : v.trim();
    }

    public Pattern dtpaPattern() {
        return dtpaPattern;
    }
}
