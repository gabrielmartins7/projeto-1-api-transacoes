package io.github.gabrielmartins7.transacoes.service;

import io.github.gabrielmartins7.transacoes.config.EstatisticaProperties;
import io.github.gabrielmartins7.transacoes.model.Transacao;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.OffsetDateTime;
import java.util.DoubleSummaryStatistics;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;

/**
 * Guarda as transações em memória. O Spring cria uma única instância para a
 * aplicação inteira, por isso a fila precisa aguentar acessos simultâneos.
 */
@Service
public class TransacaoService {

    private static final Logger log = LoggerFactory.getLogger(TransacaoService.class);

    private final Queue<Transacao> transacoes = new ConcurrentLinkedQueue<>();
    private final Clock relogio;
    private final EstatisticaProperties propriedades;

    public TransacaoService(Clock relogio, EstatisticaProperties propriedades) {
        this.relogio = relogio;
        this.propriedades = propriedades;
    }

    public void adicionar(Transacao transacao) {
        transacoes.add(transacao);
        log.info("Transacao registrada: valor={}, dataHora={}", transacao.valor(), transacao.dataHora());
    }

    public void limpar() {
        transacoes.clear();
        log.info("Transacoes apagadas");
    }

    /**
     * Estatísticas das transações dentro da janela configurada (60 s por padrão).
     */
    public DoubleSummaryStatistics estatisticas() {
        long inicio = System.nanoTime();
        OffsetDateTime limite = inicioDaJanela();

        DoubleSummaryStatistics estatisticas = transacoes.stream()
                .filter(t -> !t.dataHora().isBefore(limite))
                .mapToDouble(t -> t.valor().doubleValue())
                .summaryStatistics();

        log.info("Estatisticas calculadas: {} de {} transacoes guardadas estao na janela, em {} us",
                estatisticas.getCount(), transacoes.size(),
                (System.nanoTime() - inicio) / 1_000);
        return estatisticas;
    }

    /**
     * Tira da memória o que já saiu da janela e nunca mais vai entrar no cálculo.
     * Sem isso, a fila cresceria sem limite enquanto a aplicação estiver no ar.
     */
    @Scheduled(fixedDelayString = "${estatistica.limpeza:10s}")
    public void removerForaDaJanela() {
        OffsetDateTime limite = inicioDaJanela();
        int antes = transacoes.size();
        transacoes.removeIf(t -> t.dataHora().isBefore(limite));
        int removidas = antes - transacoes.size();
        if (removidas > 0) {
            log.info("Limpeza: {} transacoes fora da janela removidas da memoria", removidas);
        }
    }

    public int quantidadeGuardada() {
        return transacoes.size();
    }

    private OffsetDateTime inicioDaJanela() {
        return OffsetDateTime.now(relogio).minus(propriedades.janela());
    }
}
