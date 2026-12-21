package io.github.gabrielmartins7.transacoes.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Cabeçalho da documentação. A tela fica em /swagger-ui.html e o JSON em /v3/api-docs.
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI documentacao() {
        return new OpenAPI().info(new Info()
                .title("API de transações")
                .version("1.0")
                .description("Recebe transações e devolve estatísticas da janela configurada (60 s por padrão). "
                        + "Os dados ficam só em memória."));
    }
}
