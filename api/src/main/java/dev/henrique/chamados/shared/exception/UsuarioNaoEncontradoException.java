package dev.henrique.chamados.shared.exception;

import org.springframework.http.HttpStatus;

public class UsuarioNaoEncontradoException extends NegocioException {
    public UsuarioNaoEncontradoException() {
        super(HttpStatus.NOT_FOUND, "usuario-nao-encontrado", "Usuário não encontrado", "Usuário não encontrado");
    }
}
