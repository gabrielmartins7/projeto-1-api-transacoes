package io.github.gabrielmartins7.transacoes.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;

/**
 * Relógio da aplicação como bean. No código, "agora" vem daqui e não de
 * OffsetDateTime.now() solto, para os testes poderem usar um relógio parado.
 */
@Configuration
public class RelogioConfig {

    @Bean
    public Clock relogio() {
        return Clock.systemUTC();
    }
}
