package io.github.gabrielmartins7.transacoes.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

/**
 * JSON recebido em POST /transacao. As anotações só valem com @Valid no controller.
 */
public record TransacaoRequest(
        @NotNull @PositiveOrZero BigDecimal valor,
        @NotNull @PastOrPresent OffsetDateTime dataHora) {
}
