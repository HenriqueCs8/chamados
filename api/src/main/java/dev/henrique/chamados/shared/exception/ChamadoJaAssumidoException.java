package dev.henrique.chamados.shared.exception;

import org.springframework.http.HttpStatus;

public class ChamadoJaAssumidoException extends NegocioException {
    public ChamadoJaAssumidoException() {
        super(HttpStatus.CONFLICT, "ja-assumido", "Chamado já assumido", "Outro atendente já assumiu este chamado");
    }
}
