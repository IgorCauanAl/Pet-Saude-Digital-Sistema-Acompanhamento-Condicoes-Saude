package br.gov.saude.esushelper.domain.service;

import br.gov.saude.esushelper.domain.model.ClassificacaoDesempenho;
import br.gov.saude.esushelper.domain.model.GestanteAvaliacao;

import java.util.List;

public final class EquipeScoreService {

    public record ScoreEquipe(int pontuacaoObtida, int pontuacaoMaxima, double percentual, ClassificacaoDesempenho classificacao, int totalGestantes, int totalAvaliadas) {}

    public ScoreEquipe calcular(List<GestanteAvaliacao> gestantes) {
        int obtida = 0;
        int maxima = 0;
        int total = 0;
        int avaliadas = 0;
        if (gestantes != null) {
            for (GestanteAvaliacao g : gestantes) {
                if (g == null) continue;
                total++;
                // considera apenas registros com denominador > 0 (elegíveis/avaliados)
                if (g.pontuacaoMaxima() > 0) {
                    obtida += g.pontuacaoObtida();
                    maxima += g.pontuacaoMaxima();
                    avaliadas++;
                }
            }
        }
        boolean avaliavel = maxima > 0;
        double percentual = avaliavel ? (obtida * 100.0 / maxima) : 0.0;
        return new ScoreEquipe(obtida, maxima, percentual, ClassificacaoDesempenho.porPercentual(percentual, avaliavel), total, avaliadas);
    }
}
