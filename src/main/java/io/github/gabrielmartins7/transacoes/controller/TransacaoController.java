package io.github.gabrielmartins7.transacoes.controller;

import io.github.gabrielmartins7.transacoes.dto.TransacaoRequest;
import io.github.gabrielmartins7.transacoes.model.Transacao;
import io.github.gabrielmartins7.transacoes.service.TransacaoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Transações")
@RestController
@RequestMapping("/transacao")
public class TransacaoController {

    private final TransacaoService service;

    // Injeção pelo construtor: o Spring entrega o TransacaoService pronto.
    public TransacaoController(TransacaoService service) {
        this.service = service;
    }

    @Operation(summary = "Registra uma transação")
    @ApiResponse(responseCode = "201", description = "Transação aceita")
    @ApiResponse(responseCode = "422", description = "Valor negativo, data no futuro ou campo faltando")
    @ApiResponse(responseCode = "400", description = "JSON inválido")
    @PostMapping
    public ResponseEntity<Void> receber(@Valid @RequestBody TransacaoRequest request) {
        service.adicionar(new Transacao(request.valor(), request.dataHora()));
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @Operation(summary = "Apaga todas as transações")
    @ApiResponse(responseCode = "200", description = "Transações apagadas")
    @DeleteMapping
    public ResponseEntity<Void> limpar() {
        service.limpar();
        return ResponseEntity.ok().build();
    }
}
