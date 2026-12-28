package br.gov.saude.esushelper.config;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.Map;

public record EquipesConfig(@JsonProperty("mapeamento-tipo") Map<String, String> mapeamentoTipo) {
    public EquipesConfig {
        mapeamentoTipo = mapeamentoTipo == null ? Map.of() : Map.copyOf(mapeamentoTipo);
    }
}
