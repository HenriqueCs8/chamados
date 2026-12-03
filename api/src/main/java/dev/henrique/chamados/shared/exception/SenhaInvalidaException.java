package dev.henrique.chamados.shared.exception;

import org.springframework.http.HttpStatus;

public class SenhaInvalidaException extends NegocioException {
    public SenhaInvalidaException() {
        super(HttpStatus.BAD_REQUEST, "senha-invalida", "Senha inválida",
                "Senha longa demais. Use até 72 caracteres (letras acentuadas contam como dois)");
    }
}
