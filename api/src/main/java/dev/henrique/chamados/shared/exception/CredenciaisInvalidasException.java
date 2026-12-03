package dev.henrique.chamados.shared.exception;

import org.springframework.http.HttpStatus;

public class CredenciaisInvalidasException extends NegocioException {
    public CredenciaisInvalidasException() {
        super(HttpStatus.UNAUTHORIZED, "credenciais-invalidas", "Credenciais inválidas", "E-mail ou senha inválidos");
    }
}
