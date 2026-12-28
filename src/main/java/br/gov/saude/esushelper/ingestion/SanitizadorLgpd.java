package br.gov.saude.esushelper.ingestion;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public final class SanitizadorLgpd {

    public void excluirArquivoTemporario(Path path) {
        if (path == null) {
            return;
        }
        try {
            Files.deleteIfExists(path);
        } catch (IOException e) {
            // Melhor esforço: não vazar PII; o chamador pode registrar log de auditoria.
            System.err.println("Falha ao excluir arquivo temporário (LGPD): " + path.getFileName());
        }
    }
}
