package io.github.gabrielmartins7.transacoes.dto;

import org.junit.jupiter.api.Test;

import java.util.DoubleSummaryStatistics;

import static org.assertj.core.api.Assertions.assertThat;

class EstatisticaResponseTest {

    @Test
    void semDadosDevolveTudoZeroENaoInfinito() {
        // Vazio, o DoubleSummaryStatistics tem min=Infinity e max=-Infinity.
        EstatisticaResponse r = EstatisticaResponse.de(new DoubleSummaryStatistics());

        assertThat(r).isEqualTo(new EstatisticaResponse(0, 0, 0, 0, 0));
    }

    @Test
    void copiaOsValoresCalculados() {
        DoubleSummaryStatistics e = new DoubleSummaryStatistics();
        e.accept(10);
        e.accept(30);

        assertThat(EstatisticaResponse.de(e)).isEqualTo(new EstatisticaResponse(2, 40, 20, 10, 30));
    }
}
