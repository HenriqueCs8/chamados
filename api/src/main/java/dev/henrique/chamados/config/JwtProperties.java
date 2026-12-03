package dev.henrique.chamados.config;

import java.nio.charset.StandardCharsets;
import java.time.Duration;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "chamados.jwt")
public record JwtProperties(String secret, Duration expiracao) {
    public JwtProperties {
        if (secret == null || secret.getBytes(StandardCharsets.UTF_8).length < 32) {
            throw new IllegalStateException("JWT_SECRET precisa ter pelo menos 32 caracteres");
        }
        if (expiracao == null) {
            expiracao = Duration.ofHours(1);
        }
    }
}
