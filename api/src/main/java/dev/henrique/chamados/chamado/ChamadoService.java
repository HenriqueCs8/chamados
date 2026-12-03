package dev.henrique.chamados.chamado;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Stream;

import dev.henrique.chamados.auth.UsuarioLogado;
import dev.henrique.chamados.chamado.dto.ChamadoDetalhe;
import dev.henrique.chamados.chamado.dto.ChamadoResumo;
import dev.henrique.chamados.chamado.dto.NovoChamadoRequest;
import dev.henrique.chamados.comentario.Comentario;
import dev.henrique.chamados.comentario.ComentarioRepository;
import dev.henrique.chamados.comentario.dto.ComentarioResponse;
import dev.henrique.chamados.historico.CampoHistorico;
import dev.henrique.chamados.historico.Historico;
import dev.henrique.chamados.historico.HistoricoRepository;
import dev.henrique.chamados.historico.dto.HistoricoResponse;
import dev.henrique.chamados.shared.exception.ChamadoNaoEncontradoException;
import dev.henrique.chamados.shared.web.Pagina;
import dev.henrique.chamados.usuario.UsuarioService;
import dev.henrique.chamados.usuario.dto.UsuarioResumo;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ChamadoService {
    static final int TAMANHO_MAXIMO = 50;

    private final ChamadoRepository chamados;
    private final ComentarioRepository comentarios;
    private final HistoricoRepository historicos;
    private final UsuarioService usuarios;

    public ChamadoService(ChamadoRepository chamados, ComentarioRepository comentarios,
            HistoricoRepository historicos, UsuarioService usuarios) {
        this.chamados = chamados;
        this.comentarios = comentarios;
        this.historicos = historicos;
        this.usuarios = usuarios;
    }

    @Transactional
    public ChamadoDetalhe abrir(UsuarioLogado usuario, NovoChamadoRequest request) {
        Chamado chamado = new Chamado(request.titulo().trim(), request.descricao().trim(), request.prioridade(),
                usuario.id());
        return detalhe(chamados.save(chamado), usuario);
    }

    @Transactional(readOnly = true)
    public Pagina<ChamadoResumo> listar(UsuarioLogado usuario, FiltroChamados filtro, int pagina, int tamanho) {
        PageRequest pedido = PageRequest.of(Math.max(pagina, 0), Math.clamp(tamanho, 1, TAMANHO_MAXIMO));
        Page<Chamado> resultado = chamados.findAll(ChamadoEspecificacoes.busca(usuario, filtro), pedido);

        Map<Long, UsuarioResumo> nomes = usuarios.resumos(resultado.getContent().stream()
                .flatMap(c -> Stream.of(c.getSolicitanteId(), c.getResponsavelId()))
                .toList());
        return Pagina.de(resultado, c -> new ChamadoResumo(c.getId(), c.getTitulo(), c.getPrioridade(),
                c.getStatus(), nomes.get(c.getSolicitanteId()), nomes.get(c.getResponsavelId()), c.getCriadoEm(),
                c.getAtualizadoEm()));
    }

    @Transactional(readOnly = true)
    public ChamadoDetalhe detalhar(UsuarioLogado usuario, Long id) {
        return detalhe(carregar(usuario, id), usuario);
    }

    @Transactional
    public ChamadoDetalhe assumir(UsuarioLogado atendente, Long id) {
        Chamado chamado = carregar(atendente, id);
        StatusChamado statusAntes = chamado.getStatus();
        chamado.assumir(atendente.id());
        gravar(chamado);
        registrar(chamado, atendente, CampoHistorico.STATUS, statusAntes.name(), chamado.getStatus().name());
        registrar(chamado, atendente, CampoHistorico.RESPONSAVEL, null, nome(atendente.id()));
        return detalhe(chamado, atendente);
    }

    @Transactional
    public ChamadoDetalhe devolver(UsuarioLogado atendente, Long id) {
        Chamado chamado = carregar(atendente, id);
        StatusChamado statusAntes = chamado.getStatus();
        chamado.devolver(atendente.id());
        gravar(chamado);
        registrar(chamado, atendente, CampoHistorico.STATUS, statusAntes.name(), chamado.getStatus().name());
        registrar(chamado, atendente, CampoHistorico.RESPONSAVEL, nome(atendente.id()), null);
        return detalhe(chamado, atendente);
    }

    @Transactional
    public ChamadoDetalhe resolver(UsuarioLogado atendente, Long id, String solucao) {
        Chamado chamado = carregar(atendente, id);
        StatusChamado statusAntes = chamado.getStatus();
        chamado.resolver(atendente.id());
        gravar(chamado);
        comentarios.save(new Comentario(chamado.getId(), atendente.id(), "Solução: " + solucao.trim()));
        registrar(chamado, atendente, CampoHistorico.STATUS, statusAntes.name(), chamado.getStatus().name());
        return detalhe(chamado, atendente);
    }

    @Transactional
    public ChamadoDetalhe reabrir(UsuarioLogado usuario, Long id, String motivo) {
        Chamado chamado = carregar(usuario, id);
        StatusChamado statusAntes = chamado.getStatus();
        Long responsavelAntes = chamado.getResponsavelId();
        chamado.reabrir(usuario.id());
        gravar(chamado);
        comentarios.save(new Comentario(chamado.getId(), usuario.id(), "Reaberto: " + motivo.trim()));
        registrar(chamado, usuario, CampoHistorico.STATUS, statusAntes.name(), chamado.getStatus().name());
        registrar(chamado, usuario, CampoHistorico.RESPONSAVEL, nome(responsavelAntes), null);
        return detalhe(chamado, usuario);
    }

    @Transactional
    public ChamadoDetalhe mudarPrioridade(UsuarioLogado atendente, Long id, Prioridade nova) {
        Chamado chamado = carregar(atendente, id);
        Prioridade antes = chamado.getPrioridade();
        if (antes == nova) {
            return detalhe(chamado, atendente);
        }
        chamado.mudarPrioridade(nova);
        gravar(chamado);
        registrar(chamado, atendente, CampoHistorico.PRIORIDADE, antes.name(), nova.name());
        return detalhe(chamado, atendente);
    }

    @Transactional
    public ComentarioResponse comentar(UsuarioLogado usuario, Long id, String texto) {
        Chamado chamado = carregar(usuario, id);
        chamado.garantirQueAceitaComentario();
        Comentario comentario = comentarios.save(new Comentario(chamado.getId(), usuario.id(), texto.trim()));
        return new ComentarioResponse(comentario.getId(), usuarios.resumos(List.of(usuario.id())).get(usuario.id()),
                comentario.getTexto(), comentario.getCriadoEm());
    }

    @Transactional(readOnly = true)
    public List<ComentarioResponse> comentarios(UsuarioLogado usuario, Long id) {
        Chamado chamado = carregar(usuario, id);
        List<Comentario> lista = comentarios.findByChamadoIdOrderByCriadoEmAscIdAsc(chamado.getId());
        Map<Long, UsuarioResumo> autores = usuarios.resumos(lista.stream().map(Comentario::getAutorId).toList());
        return lista.stream()
                .map(c -> new ComentarioResponse(c.getId(), autores.get(c.getAutorId()), c.getTexto(), c.getCriadoEm()))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<HistoricoResponse> historico(UsuarioLogado usuario, Long id) {
        Chamado chamado = carregar(usuario, id);
        List<Historico> lista = historicos.findByChamadoIdOrderByCriadoEmAscIdAsc(chamado.getId());
        Map<Long, UsuarioResumo> autores = usuarios.resumos(lista.stream().map(Historico::getAutorId).toList());
        return lista.stream()
                .map(h -> new HistoricoResponse(h.getId(), autores.get(h.getAutorId()), h.getCampo(),
                        h.getValorAnterior(), h.getValorNovo(), h.getCriadoEm()))
                .toList();
    }

    private Chamado carregar(UsuarioLogado usuario, Long id) {
        return chamados.findById(id)
                .filter(c -> c.visivelPara(usuario.id(), usuario.ehAtendente()))
                .orElseThrow(() -> new ChamadoNaoEncontradoException(id));
    }

    // flush na hora para o conflito de versão estourar antes de gravar o histórico
    private void gravar(Chamado chamado) {
        chamados.saveAndFlush(chamado);
    }

    private void registrar(Chamado chamado, UsuarioLogado autor, CampoHistorico campo, String antes, String depois) {
        historicos.save(new Historico(chamado.getId(), autor.id(), campo, antes, depois));
    }

    private String nome(Long usuarioId) {
        if (usuarioId == null) {
            return null;
        }
        UsuarioResumo resumo = usuarios.resumos(List.of(usuarioId)).get(usuarioId);
        return resumo != null ? resumo.nome() : null;
    }

    private ChamadoDetalhe detalhe(Chamado chamado, UsuarioLogado usuario) {
        Map<Long, UsuarioResumo> nomes = usuarios.resumos(
                Stream.of(chamado.getSolicitanteId(), chamado.getResponsavelId()).filter(Objects::nonNull).toList());
        List<Acao> acoes = chamado.acoesPara(usuario.id(), usuario.ehAtendente()).stream().sorted().toList();
        return new ChamadoDetalhe(chamado.getId(), chamado.getTitulo(), chamado.getDescricao(),
                chamado.getPrioridade(), chamado.getStatus(), nomes.get(chamado.getSolicitanteId()),
                nomes.get(chamado.getResponsavelId()), chamado.getCriadoEm(), chamado.getAtualizadoEm(),
                chamado.getResolvidoEm(), acoes);
    }
}
