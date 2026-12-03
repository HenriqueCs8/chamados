package dev.henrique.chamados.shared.validation;

import java.nio.charset.StandardCharsets;

public final class Senha {
    // BCrypt só aceita até 72 bytes (letra com acento conta 2)
    private static final int LIMITE_BCRYPT_BYTES = 72;

    private Senha() {
    }

    public static boolean cabeNoBcrypt(String senha) {
        return senha.getBytes(StandardCharsets.UTF_8).length <= LIMITE_BCRYPT_BYTES;
    }
}
