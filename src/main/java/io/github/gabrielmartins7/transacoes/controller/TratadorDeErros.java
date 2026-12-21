package io.github.gabrielmartins7.transacoes.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.stream.Collectors;

/**
 * Troca as respostas de erro padrão do Spring (400 com JSON) pelas do desafio.
 * O contrato exige resposta sem corpo, então o motivo do erro vai para o log.
 */
@RestControllerAdvice
public class TratadorDeErros {

    private static final Logger log = LoggerFactory.getLogger(TratadorDeErros.class);

    // Validação reprovada: @NotNull, @PositiveOrZero ou @PastOrPresent.
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Void> validacao(MethodArgumentNotValidException erro) {
        String motivos = erro.getBindingResult().getFieldErrors().stream()
                .map(campo -> campo.getField() + " " + campo.getDefaultMessage())
                .sorted()
                .collect(Collectors.joining("; "));
        log.warn("Transacao recusada (422): {}", motivos);
        return ResponseEntity.status(422).build();
    }

    // JSON que o Spring não conseguiu ler.
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Void> jsonInvalido(HttpMessageNotReadableException erro) {
        log.warn("Requisicao com JSON invalido (400): {}", erro.getMostSpecificCause().getMessage());
        return ResponseEntity.badRequest().build();
    }
}
