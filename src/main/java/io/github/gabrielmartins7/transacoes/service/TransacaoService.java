package io.github.gabrielmartins7.transacoes.service;

import io.github.gabrielmartins7.transacoes.model.Transacao;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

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

    public void adicionar(Transacao transacao) {
        transacoes.add(transacao);
        log.info("Transacao registrada: valor={}, dataHora={}", transacao.valor(), transacao.dataHora());
    }

    public void limpar() {
        transacoes.clear();
        log.info("Transacoes apagadas");
    }
}
