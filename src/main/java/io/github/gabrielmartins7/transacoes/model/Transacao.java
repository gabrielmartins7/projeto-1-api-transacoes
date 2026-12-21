package io.github.gabrielmartins7.transacoes.model;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

/**
 * Transação guardada em memória, separada do formato da API.
 */
public record Transacao(BigDecimal valor, OffsetDateTime dataHora) {
}
