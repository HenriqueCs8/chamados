package dev.henrique.chamados.shared.exception;

import java.net.URI;
import java.time.Instant;
import java.util.Map;

import com.fasterxml.jackson.annotation.JsonAnyGetter;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;

// sem o @JsonAnyGetter, timestamp e erros iriam parar dentro de "properties"
public class Problema extends ProblemDetail {
    Problema(HttpStatus status, String tipo, String titulo, String detalhe, String caminho) {
        super(status.value());
        setType(URI.create("/erros/" + tipo));
        setTitle(titulo);
        setDetail(detalhe);
        setInstance(URI.create(caminho));
        setProperty("timestamp", Instant.now());
    }

    @Override
    @JsonAnyGetter
    public Map<String, Object> getProperties() {
        return super.getProperties();
    }
}
