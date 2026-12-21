package io.github.gabrielmartins7.transacoes.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * Troca as respostas de erro padrão do Spring (400 com JSON) pelas do desafio.
 */
@RestControllerAdvice
public class TratadorDeErros {

    // Validação reprovada: @NotNull, @PositiveOrZero ou @PastOrPresent.
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Void> validacao() {
        return ResponseEntity.status(422).build();
    }

    // JSON que o Spring não conseguiu ler.
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Void> jsonInvalido() {
        return ResponseEntity.badRequest().build();
    }
}
