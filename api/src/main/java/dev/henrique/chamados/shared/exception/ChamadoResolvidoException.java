package dev.henrique.chamados.shared.exception;

import org.springframework.http.HttpStatus;

public class ChamadoResolvidoException extends NegocioException {
    public ChamadoResolvidoException() {
        super(HttpStatus.UNPROCESSABLE_ENTITY, "chamado-resolvido", "Chamado resolvido", "Chamado resolvido não recebe comentário; reabra se o problema voltou");
    }
}
