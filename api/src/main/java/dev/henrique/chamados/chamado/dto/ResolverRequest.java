package dev.henrique.chamados.chamado.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// 1990 porque ainda leva "Solução: " na frente e o comentário vai até 2000
public record ResolverRequest(
        @NotBlank @Size(min = 10, max = 1990, message = "descreva a solução em pelo menos 10 caracteres")
        String solucao) {
}
