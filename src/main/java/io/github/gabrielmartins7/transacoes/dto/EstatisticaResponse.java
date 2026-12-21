package io.github.gabrielmartins7.transacoes.dto;

import java.util.DoubleSummaryStatistics;

/**
 * JSON devolvido em GET /estatistica.
 */
public record EstatisticaResponse(long count, double sum, double avg, double min, double max) {

    public static EstatisticaResponse de(DoubleSummaryStatistics estatisticas) {
        // Sem transações, o DoubleSummaryStatistics devolve min=Infinity e max=-Infinity.
        // O desafio pede tudo zero.
        if (estatisticas.getCount() == 0) {
            return new EstatisticaResponse(0, 0, 0, 0, 0);
        }
        return new EstatisticaResponse(
                estatisticas.getCount(),
                estatisticas.getSum(),
                estatisticas.getAverage(),
                estatisticas.getMin(),
                estatisticas.getMax());
    }
}
