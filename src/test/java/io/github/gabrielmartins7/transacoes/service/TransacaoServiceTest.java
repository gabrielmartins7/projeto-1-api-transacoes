package io.github.gabrielmartins7.transacoes.service;

import io.github.gabrielmartins7.transacoes.config.EstatisticaProperties;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import io.github.gabrielmartins7.transacoes.model.Transacao;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.DoubleSummaryStatistics;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

/**
 * Teste de unidade: sem Spring, sem HTTP. O relógio é parado em 12:00:00,
 * então "61 segundos atrás" é exato e o teste não depende da hora em que roda.
 */
class TransacaoServiceTest {

    private static final Instant AGORA = Instant.parse("2026-12-21T12:00:00Z");

    private TransacaoService service;

    @BeforeEach
    void preparar() {
        service = criarService(Duration.ofSeconds(60));
    }

    private static TransacaoService criarService(Duration janela) {
        return new TransacaoService(Clock.fixed(AGORA, ZoneOffset.UTC),
                new EstatisticaProperties(janela, Duration.ofSeconds(10)),
                new SimpleMeterRegistry());
    }

    private static Transacao transacao(String valor, long segundosAtras) {
        return new Transacao(new BigDecimal(valor),
                OffsetDateTime.ofInstant(AGORA.minusSeconds(segundosAtras), ZoneOffset.UTC));
    }

    @Test
    void semTransacoesAContagemEZero() {
        assertThat(service.estatisticas().getCount()).isZero();
    }

    @Test
    void calculaContagemSomaMediaMinimoEMaximo() {
        service.adicionar(transacao("10", 1));
        service.adicionar(transacao("20", 2));
        service.adicionar(transacao("30.5", 3));

        DoubleSummaryStatistics e = service.estatisticas();

        assertThat(e.getCount()).isEqualTo(3);
        assertThat(e.getSum()).isEqualTo(60.5);
        assertThat(e.getAverage()).isCloseTo(20.1667, within(0.0001));
        assertThat(e.getMin()).isEqualTo(10);
        assertThat(e.getMax()).isEqualTo(30.5);
    }

    @Test
    void transacaoCom61SegundosFicaForaDaJanela() {
        service.adicionar(transacao("1000", 61));
        service.adicionar(transacao("10", 59));

        DoubleSummaryStatistics e = service.estatisticas();

        assertThat(e.getCount()).isEqualTo(1);
        assertThat(e.getSum()).isEqualTo(10);
    }

    @Test
    void transacaoComExatos60SegundosAindaEntra() {
        service.adicionar(transacao("10", 60));

        assertThat(service.estatisticas().getCount()).isEqualTo(1);
    }

    @Test
    void limparApagaTudo() {
        service.adicionar(transacao("10", 1));
        service.adicionar(transacao("20", 1));

        service.limpar();

        assertThat(service.estatisticas().getCount()).isZero();
    }

    @Test
    void naoPerdeTransacaoComMuitasThreadsAoMesmoTempo() throws InterruptedException {
        int threads = 8;
        int porThread = 1_000;

        ExecutorService executor = Executors.newFixedThreadPool(threads);
        for (int i = 0; i < threads; i++) {
            executor.submit(() -> {
                for (int j = 0; j < porThread; j++) {
                    service.adicionar(transacao("1", 1));
                }
            });
        }
        executor.shutdown();
        assertThat(executor.awaitTermination(10, TimeUnit.SECONDS)).isTrue();

        assertThat(service.estatisticas().getCount()).isEqualTo(threads * porThread);
    }

    @Test
    void janelaConfiguravelDe120SegundosIncluiTransacaoDe90() {
        TransacaoService comJanelaMaior = criarService(Duration.ofSeconds(120));
        comJanelaMaior.adicionar(transacao("10", 90));
        comJanelaMaior.adicionar(transacao("20", 121));

        assertThat(comJanelaMaior.estatisticas().getCount()).isEqualTo(1);
    }

    @Test
    void limpezaTiraDaMemoriaSoOQueSaiuDaJanela() {
        service.adicionar(transacao("10", 5));
        service.adicionar(transacao("20", 60));
        service.adicionar(transacao("1000", 61));
        service.adicionar(transacao("2000", 3600));

        service.removerForaDaJanela();

        assertThat(service.quantidadeGuardada()).isEqualTo(2);
        assertThat(service.estatisticas().getSum()).isEqualTo(30);
    }
}
