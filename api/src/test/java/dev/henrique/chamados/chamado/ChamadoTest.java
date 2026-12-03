package dev.henrique.chamados.chamado;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.function.Consumer;

import dev.henrique.chamados.shared.exception.ChamadoJaAssumidoException;
import dev.henrique.chamados.shared.exception.ChamadoResolvidoException;
import dev.henrique.chamados.shared.exception.NaoResponsavelException;
import dev.henrique.chamados.shared.exception.NegocioException;
import dev.henrique.chamados.shared.exception.TransicaoInvalidaException;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

class ChamadoTest {
    private static final Long SOLICITANTE = 1L;
    private static final Long CARLA = 10L;
    private static final Long DIEGO = 11L;

    private static Chamado aberto() {
        return new Chamado("Impressora parada", "Não imprime desde ontem", Prioridade.MEDIA, SOLICITANTE);
    }

    private static Chamado emAtendimentoPorCarla() {
        Chamado chamado = aberto();
        chamado.assumir(CARLA);
        return chamado;
    }

    private static Chamado resolvidoPorCarla() {
        Chamado chamado = emAtendimentoPorCarla();
        chamado.resolver(CARLA);
        return chamado;
    }

    @Test
    void chamadoNovo_comecaAbertoSemResponsavel() {
        Chamado chamado = aberto();

        assertThat(chamado.getStatus()).isEqualTo(StatusChamado.ABERTO);
        assertThat(chamado.getResponsavelId()).isNull();
    }

    @Test
    void assumir_viraEmAtendimentoComResponsavel() {
        Chamado chamado = emAtendimentoPorCarla();

        assertThat(chamado.getStatus()).isEqualTo(StatusChamado.EM_ATENDIMENTO);
        assertThat(chamado.getResponsavelId()).isEqualTo(CARLA);
    }

    @Test
    void RC11_assumirChamadoJaAssumido_eConflito() {
        Chamado chamado = emAtendimentoPorCarla();

        assertThatThrownBy(() -> chamado.assumir(DIEGO)).isInstanceOf(ChamadoJaAssumidoException.class);
        assertThat(chamado.getResponsavelId()).isEqualTo(CARLA);
    }

    @Test
    void RC06_assumirChamadoResolvido_eRecusado() {
        assertThatThrownBy(() -> resolvidoPorCarla().assumir(DIEGO)).isInstanceOf(TransicaoInvalidaException.class);
    }

    @Test
    void devolver_voltaParaAFilaSemResponsavel() {
        Chamado chamado = emAtendimentoPorCarla();
        chamado.devolver(CARLA);

        assertThat(chamado.getStatus()).isEqualTo(StatusChamado.ABERTO);
        assertThat(chamado.getResponsavelId()).isNull();
    }

    @Test
    void RC07_soOResponsavelResolveOuDevolve() {
        Chamado chamado = emAtendimentoPorCarla();

        assertThatThrownBy(() -> chamado.resolver(DIEGO)).isInstanceOf(NaoResponsavelException.class);
        assertThatThrownBy(() -> chamado.devolver(DIEGO)).isInstanceOf(NaoResponsavelException.class);
        assertThat(chamado.getStatus()).isEqualTo(StatusChamado.EM_ATENDIMENTO);
    }

    @Test
    void RC06_resolverChamadoAberto_eRecusado() {
        assertThatThrownBy(() -> aberto().resolver(CARLA)).isInstanceOf(TransicaoInvalidaException.class);
    }

    @Test
    void resolver_marcaADataDeResolucao() {
        Chamado chamado = resolvidoPorCarla();

        assertThat(chamado.getStatus()).isEqualTo(StatusChamado.RESOLVIDO);
        assertThat(chamado.getResolvidoEm()).isNotNull();
    }

    @Test
    void reabrir_voltaParaAFilaELimpaResponsavelEData() {
        Chamado chamado = resolvidoPorCarla();
        chamado.reabrir(SOLICITANTE);

        assertThat(chamado.getStatus()).isEqualTo(StatusChamado.ABERTO);
        assertThat(chamado.getResponsavelId()).isNull();
        assertThat(chamado.getResolvidoEm()).isNull();
    }

    @Test
    void RC06_soQuemAbriuReabre_eSoSeEstiverResolvido() {
        assertThatThrownBy(() -> resolvidoPorCarla().reabrir(CARLA)).isInstanceOf(TransicaoInvalidaException.class);
        assertThatThrownBy(() -> aberto().reabrir(SOLICITANTE)).isInstanceOf(TransicaoInvalidaException.class);
    }

    @Test
    void RC09_chamadoResolvidoNaoAceitaComentario() {
        assertThatThrownBy(() -> resolvidoPorCarla().garantirQueAceitaComentario())
                .isInstanceOf(ChamadoResolvidoException.class);
    }

    @Test
    void mudarPrioridade_soEnquantoNaoResolvido() {
        Chamado chamado = aberto();
        chamado.mudarPrioridade(Prioridade.ALTA);
        assertThat(chamado.getPrioridade()).isEqualTo(Prioridade.ALTA);

        assertThatThrownBy(() -> resolvidoPorCarla().mudarPrioridade(Prioridade.BAIXA))
                .isInstanceOf(TransicaoInvalidaException.class);
    }

    @Test
    void RC04_solicitanteSoVeOProprio_atendenteVeTodos() {
        Chamado chamado = aberto();

        assertThat(chamado.visivelPara(SOLICITANTE, false)).isTrue();
        assertThat(chamado.visivelPara(99L, false)).isFalse();
        assertThat(chamado.visivelPara(CARLA, true)).isTrue();
    }

    @ParameterizedTest
    @EnumSource(StatusChamado.class)
    void acoesPermitidas_batemComOQueRealmenteFunciona(StatusChamado situacao) {
        conferir(situacao, SOLICITANTE, false);
        conferir(situacao, CARLA, true);
        conferir(situacao, DIEGO, true);
        conferir(situacao, 99L, false);
    }

    private static void conferir(StatusChamado situacao, Long usuario, boolean atendente) {
        for (Acao acao : Acao.values()) {
            Chamado chamado = naSituacao(situacao);
            boolean anunciada = chamado.acoesPara(usuario, atendente).contains(acao);
            boolean funciona = tentar(chamado, acao, usuario, atendente);
            assertThat(anunciada)
                    .as("%s para usuário %d (atendente=%s) com status %s", acao, usuario, atendente, situacao)
                    .isEqualTo(funciona);
        }
    }

    private static Chamado naSituacao(StatusChamado situacao) {
        return switch (situacao) {
            case ABERTO -> aberto();
            case EM_ATENDIMENTO -> emAtendimentoPorCarla();
            case RESOLVIDO -> resolvidoPorCarla();
        };
    }

    private static boolean tentar(Chamado chamado, Acao acao, Long usuario, boolean atendente) {
        Consumer<Chamado> operacao = switch (acao) {
            case ASSUMIR -> c -> exigirAtendente(atendente).andThen(x -> x.assumir(usuario)).accept(c);
            case DEVOLVER -> c -> exigirAtendente(atendente).andThen(x -> x.devolver(usuario)).accept(c);
            case RESOLVER -> c -> exigirAtendente(atendente).andThen(x -> x.resolver(usuario)).accept(c);
            case MUDAR_PRIORIDADE -> c -> exigirAtendente(atendente)
                    .andThen(x -> x.mudarPrioridade(Prioridade.ALTA)).accept(c);
            case REABRIR -> c -> c.reabrir(usuario);
            case COMENTAR -> Chamado::garantirQueAceitaComentario;
        };
        try {
            operacao.accept(chamado);
            return true;
        } catch (NegocioException | SemPermissao e) {
            return false;
        }
    }

    private static Consumer<Chamado> exigirAtendente(boolean atendente) {
        return c -> {
            if (!atendente) {
                throw new SemPermissao();
            }
        };
    }

    private static final class SemPermissao extends RuntimeException {
    }
}
