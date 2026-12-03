package dev.henrique.chamados.auth;

import jakarta.validation.constraints.NotBlank;

public record LoginRequest(@NotBlank String email, @NotBlank String senha) {
    @Override
    public String toString() {
        return "LoginRequest[email=" + email + "]";
    }
}
