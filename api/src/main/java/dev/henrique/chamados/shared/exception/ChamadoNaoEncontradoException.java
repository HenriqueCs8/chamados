package dev.henrique.chamados.shared.exception;

import org.springframework.http.HttpStatus;

public class ChamadoNaoEncontradoException extends NegocioException {
    public ChamadoNaoEncontradoException(Long id) {
        super(HttpStatus.NOT_FOUND, "chamado-nao-encontrado", "Chamado não encontrado", "Chamado " + id + " não encontrado");
    }
}
