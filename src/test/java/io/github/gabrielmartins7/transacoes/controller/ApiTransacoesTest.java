package io.github.gabrielmartins7.transacoes.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.OffsetDateTime;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Teste de integração: sobe o Spring inteiro e chama a API por HTTP simulado
 * (MockMvc), passando por Jackson, validação, controller, service e tratador de erros.
 */
@SpringBootTest
@AutoConfigureMockMvc
class ApiTransacoesTest {

    @Autowired
    private MockMvc mvc;

    @BeforeEach
    void limparDados() throws Exception {
        // O service é um só para todos os testes: sem isso, um teste vê os dados do outro.
        mvc.perform(delete("/transacao"));
    }

    private static String json(String valor, OffsetDateTime dataHora) {
        return "{\"valor\": " + valor + ", \"dataHora\": \"" + dataHora + "\"}";
    }

    private static String haSegundos(long segundos) {
        return OffsetDateTime.now().minusSeconds(segundos).toString();
    }

    private void postar(String corpo, int statusEsperado) throws Exception {
        mvc.perform(post("/transacao").contentType(MediaType.APPLICATION_JSON).content(corpo))
                .andExpect(status().is(statusEsperado))
                .andExpect(content().string(""));
    }

    @Test
    void transacaoValidaDevolve201SemCorpo() throws Exception {
        postar(json("123.45", OffsetDateTime.now().minusSeconds(5)), 201);
    }

    @Test
    void valorZeroEhAceito() throws Exception {
        postar(json("0", OffsetDateTime.now().minusSeconds(5)), 201);
    }

    @Test
    void valorNegativoDevolve422() throws Exception {
        postar(json("-0.01", OffsetDateTime.now().minusSeconds(5)), 201);
    }

    @Test
    void dataNoFuturoDevolve422() throws Exception {
        postar(json("10", OffsetDateTime.now().plusMinutes(5)), 422);
    }

    @Test
    void semValorDevolve422() throws Exception {
        postar("{\"dataHora\": \"" + haSegundos(5) + "\"}", 422);
    }

    @Test
    void semDataHoraDevolve422() throws Exception {
        postar("{\"valor\": 10}", 422);
    }

    @ParameterizedTest(name = "JSON invalido: {0}")
    @ValueSource(strings = {
            "{\"valor\": \"abc\", \"dataHora\": \"2026-12-21T10:00:00-03:00\"}",
            "{\"valor\": 10, \"dataHora\": \"ontem\"}",
            "{\"valor\": 10,",
            ""
    })
    void jsonInvalidoDevolve400(String corpo) throws Exception {
        postar(corpo, 400);
    }

    @Test
    void estatisticaSemTransacoesDevolveTudoZero() throws Exception {
        mvc.perform(get("/estatistica"))
                .andExpect(status().isOk())
                .andExpect(content().json("{\"count\":0,\"sum\":0,\"avg\":0,\"min\":0,\"max\":0}"));
    }

    @Test
    void fluxoCompletoPostEstatisticaDelete() throws Exception {
        postar(json("10", OffsetDateTime.now().minusSeconds(5)), 201);
        postar(json("30", OffsetDateTime.now().minusSeconds(10)), 201);
        postar(json("1000", OffsetDateTime.now().minusMinutes(2)), 201);

        mvc.perform(get("/estatistica"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.count").value(2))
                .andExpect(jsonPath("$.sum").value(40.0))
                .andExpect(jsonPath("$.avg").value(20.0))
                .andExpect(jsonPath("$.min").value(10.0))
                .andExpect(jsonPath("$.max").value(30.0));

        mvc.perform(delete("/transacao"))
                .andExpect(status().isOk())
                .andExpect(content().string(""));

        mvc.perform(get("/estatistica"))
                .andExpect(jsonPath("$.count").value(0));
    }

    @Test
    void healthCheckRespondeUp() throws Exception {
        mvc.perform(get("/actuator/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));
    }

    @Test
    void metricaDeTransacoesGuardadasAcompanhaOPost() throws Exception {
        postar(json("10", OffsetDateTime.now().minusSeconds(5)), 201);
        postar(json("20", OffsetDateTime.now().minusSeconds(5)), 201);

        mvc.perform(get("/actuator/metrics/transacoes.guardadas"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.measurements[0].value").value(2.0));
    }

    @Test
    void documentacaoOpenApiListaOsEndpoints() throws Exception {
        mvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paths['/transacao'].post").exists())
                .andExpect(jsonPath("$.paths['/transacao'].delete").exists())
                .andExpect(jsonPath("$.paths['/estatistica'].get").exists());
    }
}
