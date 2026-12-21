package io.github.gabrielmartins7.transacoes.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

import java.time.Duration;

/**
 * Configurações lidas do application.properties com o prefixo "estatistica".
 * Também podem vir de variável de ambiente: ESTATISTICA_JANELA=120s.
 *
 * @param janela  período considerado no GET /estatistica
 * @param limpeza de quanto em quanto tempo as transações fora da janela saem da memória
 */
@ConfigurationProperties("estatistica")
public record EstatisticaProperties(
        @DefaultValue("60s") Duration janela,
        @DefaultValue("10s") Duration limpeza) {
}
