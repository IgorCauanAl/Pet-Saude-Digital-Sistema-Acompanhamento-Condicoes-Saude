package br.gov.saude.esushelper.config;

import java.util.Map;

public record AppConfig(
        AppMetadata app,
        Map<String, IndicadorConfig> indicadores,
        EquipesConfig equipes,
        IngestaoConfig ingestao,
        SqliteConfig sqlite
) {
}
