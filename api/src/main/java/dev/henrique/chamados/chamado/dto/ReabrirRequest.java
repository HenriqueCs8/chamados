package dev.henrique.chamados.chamado.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// 1990 porque ainda leva "Reaberto: " na frente e o comentário vai até 2000
public record ReabrirRequest(
        @NotBlank @Size(min = 10, max = 1990, message = "conte o que voltou a acontecer em pelo menos 10 caracteres")
        String motivo) {
}
