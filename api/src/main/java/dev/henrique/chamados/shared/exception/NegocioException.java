package dev.henrique.chamados.shared.exception;

import org.springframework.http.HttpStatus;

public abstract class NegocioException extends RuntimeException {
    private final HttpStatus status;
    private final String tipo;
    private final String titulo;

    protected NegocioException(HttpStatus status, String tipo, String titulo, String mensagem) {
        super(mensagem);
        this.status = status;
        this.tipo = tipo;
        this.titulo = titulo;
    }

    public HttpStatus getStatus() {
        return status;
    }

    public String getTipo() {
        return tipo;
    }

    public String getTitulo() {
        return titulo;
    }
}
