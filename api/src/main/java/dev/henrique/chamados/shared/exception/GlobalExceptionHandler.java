package dev.henrique.chamados.shared.exception;

import java.util.List;
import java.util.Map;

import jakarta.servlet.http.HttpServletRequest;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.ServletWebRequest;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {
    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(NegocioException.class)
    public ResponseEntity<ProblemDetail> negocio(NegocioException ex, HttpServletRequest request) {
        return responder(ex.getStatus(), ex.getTipo(), ex.getTitulo(), ex.getMessage(), request.getRequestURI());
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ProblemDetail> integridade(DataIntegrityViolationException ex, HttpServletRequest request) {
        log.warn("Violação de integridade em {}: {}", request.getRequestURI(), ex.getMostSpecificCause().getMessage());
        return responder(HttpStatus.CONFLICT, "conflito", "Conflito",
                "Já existe um registro com esses dados", request.getRequestURI());
    }

    @ExceptionHandler(OptimisticLockingFailureException.class)
    public ResponseEntity<ProblemDetail> concorrencia(OptimisticLockingFailureException ex,
            HttpServletRequest request) {
        return responder(HttpStatus.CONFLICT, "concorrencia", "Chamado alterado",
                "Outra pessoa alterou o chamado agora há pouco. Recarregue e tente de novo",
                request.getRequestURI());
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ProblemDetail> inesperado(Exception ex, HttpServletRequest request) {
        log.error("Erro inesperado em {}", request.getRequestURI(), ex);
        return responder(HttpStatus.INTERNAL_SERVER_ERROR, "interno", "Erro interno",
                "Erro inesperado no servidor. Tente de novo em instantes", request.getRequestURI());
    }

    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException ex,
            HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        List<Map<String, String>> erros = ex.getBindingResult().getFieldErrors().stream()
                .map(GlobalExceptionHandler::campoComErro)
                .toList();

        String caminho = request instanceof ServletWebRequest servlet ? servlet.getRequest().getRequestURI() : "";
        Problema problema = new Problema(HttpStatus.BAD_REQUEST, "validacao", "Dados inválidos",
                "Um ou mais campos são inválidos", caminho);
        problema.setProperty("erros", erros);
        return ResponseEntity.badRequest().body(problema);
    }

    private static Map<String, String> campoComErro(FieldError erro) {
        String mensagem = erro.getDefaultMessage() != null ? erro.getDefaultMessage() : "inválido";
        return Map.of("campo", erro.getField(), "mensagem", mensagem);
    }

    private static ResponseEntity<ProblemDetail> responder(HttpStatus status, String tipo, String titulo,
            String detalhe, String caminho) {
        return ResponseEntity.status(status).body(new Problema(status, tipo, titulo, detalhe, caminho));
    }
}
