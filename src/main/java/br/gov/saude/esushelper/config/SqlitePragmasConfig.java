package br.gov.saude.esushelper.config;

import com.fasterxml.jackson.annotation.JsonProperty;

public record SqlitePragmasConfig(
        @JsonProperty("foreign-keys") boolean foreignKeys,
        @JsonProperty("journal-mode") String journalMode,
        String synchronous,
        @JsonProperty("busy-timeout-ms") int busyTimeoutMs,
        @JsonProperty("temp-store") String tempStore
) {
}
