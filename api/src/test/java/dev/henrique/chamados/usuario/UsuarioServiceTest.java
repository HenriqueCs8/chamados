package dev.henrique.chamados.usuario;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import dev.henrique.chamados.shared.exception.EmailJaCadastradoException;
import dev.henrique.chamados.shared.exception.SenhaInvalidaException;
import dev.henrique.chamados.usuario.dto.CadastroRequest;
import dev.henrique.chamados.usuario.dto.UsuarioResponse;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class UsuarioServiceTest {
    @Mock
    private UsuarioRepository usuarios;

    private UsuarioService service;

    @BeforeEach
    void preparar() {
        service = new UsuarioService(usuarios, new BCryptPasswordEncoder());
        when(usuarios.save(any(Usuario.class))).thenAnswer(chamada -> chamada.getArgument(0));
    }

    @Test
    void RC01_cadastroAbertoSempreCriaSolicitante() {
        UsuarioResponse resposta = service.cadastrar(new CadastroRequest(" Ana ", "Ana@Exemplo.com", "senha-forte-123"));

        assertThat(resposta.perfil()).isEqualTo(Perfil.SOLICITANTE);
        assertThat(resposta.email()).isEqualTo("ana@exemplo.com");
        assertThat(resposta.nome()).isEqualTo("Ana");
    }

    @Test
    void RC02_emailRepetido_eRecusado() {
        when(usuarios.existsByEmail("ana@exemplo.com")).thenReturn(true);

        assertThatThrownBy(() -> service.cadastrar(new CadastroRequest("Ana", "ana@exemplo.com", "senha-forte-123")))
                .isInstanceOf(EmailJaCadastradoException.class);
        verify(usuarios, never()).save(any());
    }

    @Test
    void RC02_senhaAcimaDe72Bytes_eRecusada() {
        assertThatThrownBy(() -> service.cadastrar(new CadastroRequest("Ana", "ana@exemplo.com", "ç".repeat(37))))
                .isInstanceOf(SenhaInvalidaException.class);
    }
}
