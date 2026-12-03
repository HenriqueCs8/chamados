package dev.henrique.chamados.shared.exception;

import org.springframework.http.HttpStatus;

public class NaoResponsavelException extends NegocioException {
    public NaoResponsavelException() {
        super(HttpStatus.UNPROCESSABLE_ENTITY, "nao-responsavel", "Você não é o responsável", "Só o atendente responsável pode fazer isso");
    }
}
