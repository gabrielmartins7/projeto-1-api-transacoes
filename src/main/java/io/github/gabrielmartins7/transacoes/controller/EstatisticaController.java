package io.github.gabrielmartins7.transacoes.controller;

import io.github.gabrielmartins7.transacoes.dto.EstatisticaResponse;
import io.github.gabrielmartins7.transacoes.service.TransacaoService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class EstatisticaController {

    private final TransacaoService service;

    public EstatisticaController(TransacaoService service) {
        this.service = service;
    }

    @GetMapping("/estatistica")
    public EstatisticaResponse estatistica() {
        return EstatisticaResponse.de(service.estatisticas());
    }
}
