package br.gov.saude.esushelper.ingestion;

public class CsvIngestionException extends RuntimeException {
    public CsvIngestionException(String message) {
        super(message);
    }

    public CsvIngestionException(String message, Throwable cause) {
        super(message, cause);
    }
}
