package dev.henrique.chamados.shared.exception;

import org.springframework.http.HttpStatus;

public class EmailJaCadastradoException extends NegocioException {
    public EmailJaCadastradoException() {
        super(HttpStatus.CONFLICT, "email-duplicado", "E-mail já cadastrado", "Já existe um usuário com este e-mail");
    }
}
