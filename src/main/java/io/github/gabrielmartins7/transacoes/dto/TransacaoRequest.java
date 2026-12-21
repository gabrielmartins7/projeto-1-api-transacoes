package io.github.gabrielmartins7.transacoes.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

/**
 * JSON recebido em POST /transacao. As anotações só valem com @Valid no controller.
 */
public record TransacaoRequest(
        @Schema(description = "Valor da transação, zero ou maior", example = "123.45")
        @NotNull @PositiveOrZero BigDecimal valor,
        @Schema(description = "Data e hora no padrão ISO 8601, nunca no futuro", example = "2026-12-21T10:00:00-03:00")
        @NotNull @PastOrPresent OffsetDateTime dataHora) {
}
