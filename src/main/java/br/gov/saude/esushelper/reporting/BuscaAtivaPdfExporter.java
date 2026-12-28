package br.gov.saude.esushelper.reporting;

import br.gov.saude.esushelper.domain.model.GestanteAvaliacao;
import br.gov.saude.esushelper.domain.model.ResultadoIndicador;
import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.stream.Collectors;

public final class BuscaAtivaPdfExporter {

    public Path exportar(ResultadoIndicador resultado, Path destino) throws IOException {
        if (destino.getParent() != null) Files.createDirectories(destino.getParent());
        Document doc = new Document(PageSize.A4.rotate());
        try (OutputStream os = Files.newOutputStream(destino)) {
            PdfWriter.getInstance(doc, os);
            doc.open();
            Font title = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 14);
            Font normal = FontFactory.getFont(FontFactory.HELVETICA, 9);
            doc.add(new Paragraph("e-SUS Helper PET - Busca Ativa (Gestação e Puerpério)", title));
            doc.add(new Paragraph("Equipe: " + nz(resultado.equipeNome()) + " | INE: " + nz(resultado.equipeIne()) + " | Tipo: " + nz(resultado.tipoEquipeAplicado()), normal));
            doc.add(new Paragraph(" "));

            PdfPTable table = new PdfPTable(new float[]{3, 2, 1, 1, 2, 1, 2, 4});
            table.setWidthPercentage(100);
            addHeader(table, "Nome");
            addHeader(table, "CPF/CNS");
            addHeader(table, "Micro");
            addHeader(table, "IG sem");
            addHeader(table, "Status");
            addHeader(table, "Score");
            addHeader(table, "Class.");
            addHeader(table, "Pendências");

            resultado.gestantes().stream()
                    .sorted(Comparator.comparingDouble(GestanteAvaliacao::percentualAtingido))
                    .forEach(g -> {
                        table.addCell(cell(nz(g.nome()), normal));
                        table.addCell(cell(nz(!isBlank(g.cpf()) ? g.cpf() : g.cns()), normal));
                        table.addCell(cell(nz(g.microarea()), normal));
                        table.addCell(cell(g.igSemanas() == null ? "" : String.valueOf(g.igSemanas()), normal));
                        table.addCell(cell(g.statusCiclo() == null ? "" : g.statusCiclo().name(), normal));
                        table.addCell(cell(String.format(java.util.Locale.ROOT, "%.1f%%", g.percentualAtingido()), normal));
                        table.addCell(cell(g.classificacaoDesempenho() == null ? "" : g.classificacaoDesempenho().name(), normal));
                        String pend = g.criterios().stream().filter(c -> c.statusAvaliacao() != null && c.statusAvaliacao().name().equals("PENDENTE"))
                                .map(c -> c.codigoCriterio()).collect(Collectors.joining(","));
                        table.addCell(cell(pend, normal));
                    });
            doc.add(table);
            doc.close();
        } catch (DocumentException e) {
            throw new IOException("Falha ao gerar PDF de busca ativa.", e);
        }
        return destino;
    }

    private static void addHeader(PdfPTable table, String text) {
        PdfPCell cell = new PdfPCell(new Phrase(text, FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9)));
        table.addCell(cell);
    }

    private static PdfPCell cell(String text, Font font) { return new PdfPCell(new Phrase(text, font)); }
    private static String nz(String s) { return s == null ? "" : s; }
    private static boolean isBlank(String s) { return s == null || s.trim().isEmpty(); }
}
