package io.github.gabrielmartins7.transacoes.controller;

import io.github.gabrielmartins7.transacoes.dto.EstatisticaResponse;
import io.github.gabrielmartins7.transacoes.service.TransacaoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Estatísticas")
@RestController
public class EstatisticaController {

    private final TransacaoService service;

    public EstatisticaController(TransacaoService service) {
        this.service = service;
    }

    @Operation(summary = "Estatísticas das transações da janela configurada",
            description = "Sem transações na janela, todos os campos vêm zerados.")
    @GetMapping("/estatistica")
    public EstatisticaResponse estatistica() {
        return EstatisticaResponse.de(service.estatisticas());
    }
}
