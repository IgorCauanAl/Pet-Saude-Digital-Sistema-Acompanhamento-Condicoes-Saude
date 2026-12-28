package br.gov.saude.esushelper.domain.strategy;

import java.util.List;
import java.util.Optional;

public final class IndicadorStrategyFactory {

    private final List<IndicadorStrategy> strategies;

    public IndicadorStrategyFactory(List<IndicadorStrategy> strategies) {
        this.strategies = List.copyOf(strategies);
    }

    public Optional<IndicadorStrategy> resolverPorListaTematica(String listaTematica) {
        if (listaTematica == null) return Optional.empty();
        return strategies.stream().filter(s -> s.suportaListaTematica(listaTematica)).findFirst();
    }

    public List<IndicadorStrategy> strategies() {
        return strategies;
    }
}
