package io.github.gabrielmartins7.transacoes.service;

import io.github.gabrielmartins7.transacoes.model.Transacao;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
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

    private static final long JANELA_SEGUNDOS = 60;

    private final Queue<Transacao> transacoes = new ConcurrentLinkedQueue<>();
    private final Clock relogio;

    public TransacaoService(Clock relogio) {
        this.relogio = relogio;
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
     * Estatísticas das transações dos últimos 60 segundos.
     */
    public DoubleSummaryStatistics estatisticas() {
        long inicio = System.nanoTime();
        OffsetDateTime limite = OffsetDateTime.now(relogio).minusSeconds(JANELA_SEGUNDOS);

        DoubleSummaryStatistics estatisticas = transacoes.stream()
                .filter(t -> !t.dataHora().isBefore(limite))
                .mapToDouble(t -> t.valor().doubleValue())
                .summaryStatistics();

        log.info("Estatisticas calculadas: {} de {} transacoes guardadas estao na janela, em {} us",
                estatisticas.getCount(), transacoes.size(),
                (System.nanoTime() - inicio) / 1_000);
        return estatisticas;
    }
}
