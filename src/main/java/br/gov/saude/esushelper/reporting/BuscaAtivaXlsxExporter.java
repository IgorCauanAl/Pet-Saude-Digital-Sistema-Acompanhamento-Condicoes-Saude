package br.gov.saude.esushelper.reporting;

import br.gov.saude.esushelper.domain.model.AvaliacaoCriterio;
import br.gov.saude.esushelper.domain.model.GestanteAvaliacao;
import br.gov.saude.esushelper.domain.model.ResultadoIndicador;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

public final class BuscaAtivaXlsxExporter {

    public Path exportar(ResultadoIndicador resultado, Path destino) throws IOException {
        try (Workbook wb = new XSSFWorkbook()) {
            Sheet sheet = wb.createSheet("Busca Ativa");
            int r = 0;
            Row header = sheet.createRow(r++);
            String[] cols = {"Nome", "CPF/CNS", "Microárea", "IG (semanas)", "Status ciclo", "Score (%)", "Classificação", "Pendências", "Ações recomendadas"};
            CellStyle headerStyle = headerStyle(wb);
            for (int i = 0; i < cols.length; i++) {
                Cell c = header.createCell(i);
                c.setCellValue(cols[i]);
                c.setCellStyle(headerStyle);
            }

            // Ordenar por pior desempenho / pendências
            List<GestanteAvaliacao> ordenadas = resultado.gestantes().stream()
                    .sorted(Comparator.comparingDouble(GestanteAvaliacao::percentualAtingido)
                            .thenComparing(g -> g.nome() == null ? "" : g.nome()))
                    .collect(Collectors.toList());

            for (GestanteAvaliacao g : ordenadas) {
                Row row = sheet.createRow(r++);
                row.createCell(0).setCellValue(nz(g.nome()));
                row.createCell(1).setCellValue(nz(!isBlank(g.cpf()) ? g.cpf() : g.cns()));
                row.createCell(2).setCellValue(nz(g.microarea()));
                row.createCell(3).setCellValue(g.igSemanas() == null ? "" : String.valueOf(g.igSemanas()));
                row.createCell(4).setCellValue(g.statusCiclo() == null ? "" : g.statusCiclo().name());
                row.createCell(5).setCellValue(String.format(java.util.Locale.ROOT, "%.1f", g.percentualAtingido()));
                row.createCell(6).setCellValue(g.classificacaoDesempenho() == null ? "" : g.classificacaoDesempenho().name());
                row.createCell(7).setCellValue(pendencias(g));
                row.createCell(8).setCellValue(acoes(g));
            }

            for (int i = 0; i < cols.length; i++) sheet.autoSizeColumn(i);

            if (destino.getParent() != null) Files.createDirectories(destino.getParent());
            try (OutputStream os = Files.newOutputStream(destino)) {
                wb.write(os);
            }
        }
        return destino;
    }

    private static String pendencias(GestanteAvaliacao g) {
        return g.criterios().stream()
                .filter(c -> c.statusAvaliacao() != null && c.statusAvaliacao().name().equals("PENDENTE"))
                .map(AvaliacaoCriterio::codigoCriterio)
                .collect(Collectors.joining(", "));
    }

    private static String acoes(GestanteAvaliacao g) {
        return g.criterios().stream()
                .filter(c -> {
                    String s = c.statusAvaliacao() == null ? "" : c.statusAvaliacao().name();
                    return s.equals("PENDENTE") || s.equals("ATENCAO_REVISAR");
                })
                .map(c -> c.codigoCriterio() + ": " + nz(c.justificativaRegra()))
                .limit(4)
                .collect(Collectors.joining(" | "));
    }

    private static CellStyle headerStyle(Workbook wb) {
        CellStyle style = wb.createCellStyle();
        Font font = wb.createFont();
        font.setBold(true);
        style.setFont(font);
        return style;
    }

    private static String nz(String s) { return s == null ? "" : s; }
    private static boolean isBlank(String s) { return s == null || s.trim().isEmpty(); }
}
