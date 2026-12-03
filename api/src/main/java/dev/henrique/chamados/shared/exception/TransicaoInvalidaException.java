package dev.henrique.chamados.shared.exception;

import org.springframework.http.HttpStatus;

public class TransicaoInvalidaException extends NegocioException {
    public TransicaoInvalidaException(String mensagem) {
        super(HttpStatus.UNPROCESSABLE_ENTITY, "transicao-invalida", "Mudança de status inválida", mensagem);
    }
}
