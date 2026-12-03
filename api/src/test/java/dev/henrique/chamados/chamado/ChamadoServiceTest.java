package dev.henrique.chamados.chamado;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.groups.Tuple.tuple;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import dev.henrique.chamados.auth.UsuarioLogado;
import dev.henrique.chamados.chamado.dto.ChamadoDetalhe;
import dev.henrique.chamados.comentario.Comentario;
import dev.henrique.chamados.comentario.ComentarioRepository;
import dev.henrique.chamados.historico.CampoHistorico;
import dev.henrique.chamados.historico.Historico;
import dev.henrique.chamados.historico.HistoricoRepository;
import dev.henrique.chamados.shared.exception.ChamadoNaoEncontradoException;
import dev.henrique.chamados.shared.exception.ChamadoResolvidoException;
import dev.henrique.chamados.usuario.Perfil;
import dev.henrique.chamados.usuario.UsuarioService;
import dev.henrique.chamados.usuario.dto.UsuarioResumo;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class ChamadoServiceTest {
    private static final UsuarioLogado ANA = new UsuarioLogado(1L, Perfil.SOLICITANTE);
    private static final UsuarioLogado BRUNO = new UsuarioLogado(2L, Perfil.SOLICITANTE);
    private static final UsuarioLogado CARLA = new UsuarioLogado(10L, Perfil.ATENDENTE);

    @Mock
    private ChamadoRepository chamados;
    @Mock
    private ComentarioRepository comentarios;
    @Mock
    private HistoricoRepository historicos;
    @Mock
    private UsuarioService usuarios;

    private ChamadoService service;
    private Chamado chamado;

    @BeforeEach
    void preparar() {
        service = new ChamadoService(chamados, comentarios, historicos, usuarios);
        chamado = new Chamado("Impressora parada", "Não imprime desde ontem", Prioridade.MEDIA, ANA.id());
        when(chamados.findById(42L)).thenReturn(Optional.of(chamado));
        when(usuarios.resumos(anyCollection())).thenReturn(Map.of(
                1L, new UsuarioResumo(1L, "Ana"),
                10L, new UsuarioResumo(10L, "Carla (TI)")));
        when(historicos.save(any(Historico.class))).thenAnswer(chamada -> chamada.getArgument(0));
        when(comentarios.save(any(Comentario.class))).thenAnswer(chamada -> chamada.getArgument(0));
    }

    @Test
    void RC10_assumir_registraStatusEResponsavelNoHistorico() {
        ChamadoDetalhe resposta = service.assumir(CARLA, 42L);

        ArgumentCaptor<Historico> linhas = ArgumentCaptor.forClass(Historico.class);
        verify(historicos, times(2)).save(linhas.capture());
        assertThat(linhas.getAllValues()).extracting(Historico::getCampo, Historico::getValorAnterior,
                Historico::getValorNovo).containsExactly(
                tuple(CampoHistorico.STATUS, "ABERTO", "EM_ATENDIMENTO"),
                tuple(CampoHistorico.RESPONSAVEL, null, "Carla (TI)"));
        assertThat(resposta.responsavel().nome()).isEqualTo("Carla (TI)");
        assertThat(resposta.acoesPermitidas()).containsExactly(Acao.DEVOLVER, Acao.RESOLVER,
                Acao.MUDAR_PRIORIDADE, Acao.COMENTAR);
    }

    @Test
    void RC11_assumir_gravaNaHoraParaOConflitoDeVersaoAparecerDentroDaTransacao() {
        service.assumir(CARLA, 42L);

        verify(chamados).saveAndFlush(chamado);
    }

    @Test
    void RC08_resolver_guardaASolucaoComoComentario() {
        chamado.assumir(CARLA.id());

        service.resolver(CARLA, 42L, "  Troquei o toner.  ");

        ArgumentCaptor<Comentario> comentario = ArgumentCaptor.forClass(Comentario.class);
        verify(comentarios).save(comentario.capture());
        assertThat(comentario.getValue().getTexto()).isEqualTo("Solução: Troquei o toner.");
        assertThat(chamado.getStatus()).isEqualTo(StatusChamado.RESOLVIDO);
    }

    @Test
    void RC04_chamadoDeOutroSolicitante_respondeNaoEncontrado() {
        assertThatThrownBy(() -> service.detalhar(BRUNO, 42L)).isInstanceOf(ChamadoNaoEncontradoException.class);
        assertThatThrownBy(() -> service.comentarios(BRUNO, 42L)).isInstanceOf(ChamadoNaoEncontradoException.class);
    }

    @Test
    void RC09_comentarEmChamadoResolvido_eRecusado() {
        chamado.assumir(CARLA.id());
        chamado.resolver(CARLA.id());

        assertThatThrownBy(() -> service.comentar(ANA, 42L, "ainda não funciona"))
                .isInstanceOf(ChamadoResolvidoException.class);
        verify(comentarios, never()).save(any());
    }

    @Test
    void mudarParaAMesmaPrioridade_naoGeraHistorico() {
        service.mudarPrioridade(CARLA, 42L, Prioridade.MEDIA);

        verify(historicos, never()).save(any());
        verify(chamados, never()).saveAndFlush(any());
    }

    @Test
    void mudarPrioridade_registraAntesEDepois() {
        service.mudarPrioridade(CARLA, 42L, Prioridade.ALTA);

        ArgumentCaptor<Historico> linha = ArgumentCaptor.forClass(Historico.class);
        verify(historicos).save(linha.capture());
        assertThat(linha.getValue().getValorAnterior()).isEqualTo("MEDIA");
        assertThat(linha.getValue().getValorNovo()).isEqualTo("ALTA");
    }

    @Test
    void solicitanteDono_veSoComentarNoChamadoAberto() {
        ChamadoDetalhe resposta = service.detalhar(ANA, 42L);

        assertThat(resposta.acoesPermitidas()).isEqualTo(List.of(Acao.COMENTAR));
    }
}
