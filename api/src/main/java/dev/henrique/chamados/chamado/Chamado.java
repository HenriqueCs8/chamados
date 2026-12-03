package dev.henrique.chamados.chamado;

import java.time.Instant;
import java.util.EnumSet;
import java.util.Set;

import dev.henrique.chamados.shared.exception.ChamadoJaAssumidoException;
import dev.henrique.chamados.shared.exception.ChamadoResolvidoException;
import dev.henrique.chamados.shared.exception.NaoResponsavelException;
import dev.henrique.chamados.shared.exception.TransicaoInvalidaException;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

@Entity
@Table(name = "chamado")
public class Chamado {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String titulo;

    @Column(nullable = false, columnDefinition = "text")
    private String descricao;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 5)
    private Prioridade prioridade;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 15)
    private StatusChamado status;

    @Column(name = "solicitante_id", nullable = false, updatable = false)
    private Long solicitanteId;

    @Column(name = "responsavel_id")
    private Long responsavelId;

    @Version
    private Long version;

    @Column(name = "criado_em", nullable = false, updatable = false)
    private Instant criadoEm;

    @Column(name = "atualizado_em", nullable = false)
    private Instant atualizadoEm;

    @Column(name = "resolvido_em")
    private Instant resolvidoEm;

    protected Chamado() {
    }

    public Chamado(String titulo, String descricao, Prioridade prioridade, Long solicitanteId) {
        this.titulo = titulo;
        this.descricao = descricao;
        this.prioridade = prioridade;
        this.solicitanteId = solicitanteId;
        this.status = StatusChamado.ABERTO;
        this.criadoEm = Instant.now();
        this.atualizadoEm = criadoEm;
    }

    public void assumir(Long atendenteId) {
        if (status == StatusChamado.EM_ATENDIMENTO) {
            throw new ChamadoJaAssumidoException();
        }
        if (status == StatusChamado.RESOLVIDO) {
            throw new TransicaoInvalidaException("Chamado resolvido não pode ser assumido; ele precisa ser reaberto");
        }
        responsavelId = atendenteId;
        status = StatusChamado.EM_ATENDIMENTO;
        tocar();
    }

    public void devolver(Long atendenteId) {
        exigirEmAtendimentoPor(atendenteId);
        responsavelId = null;
        status = StatusChamado.ABERTO;
        tocar();
    }

    public void resolver(Long atendenteId) {
        exigirEmAtendimentoPor(atendenteId);
        status = StatusChamado.RESOLVIDO;
        resolvidoEm = Instant.now();
        tocar();
    }

    public void reabrir(Long usuarioId) {
        if (!solicitanteId.equals(usuarioId)) {
            throw new TransicaoInvalidaException("Só quem abriu o chamado pode reabrir");
        }
        if (status != StatusChamado.RESOLVIDO) {
            throw new TransicaoInvalidaException("Só chamado resolvido pode ser reaberto");
        }
        responsavelId = null;
        resolvidoEm = null;
        status = StatusChamado.ABERTO;
        tocar();
    }

    public void mudarPrioridade(Prioridade nova) {
        if (status == StatusChamado.RESOLVIDO) {
            throw new TransicaoInvalidaException("Chamado resolvido não muda de prioridade");
        }
        prioridade = nova;
        tocar();
    }

    public void garantirQueAceitaComentario() {
        if (status == StatusChamado.RESOLVIDO) {
            throw new ChamadoResolvidoException();
        }
    }

    public boolean visivelPara(Long usuarioId, boolean atendente) {
        return atendente || solicitanteId.equals(usuarioId);
    }

    public Set<Acao> acoesPara(Long usuarioId, boolean atendente) {
        Set<Acao> acoes = EnumSet.noneOf(Acao.class);
        if (status != StatusChamado.RESOLVIDO) {
            acoes.add(Acao.COMENTAR);
        }
        if (atendente) {
            if (status == StatusChamado.ABERTO) {
                acoes.add(Acao.ASSUMIR);
            }
            if (status == StatusChamado.EM_ATENDIMENTO && usuarioId.equals(responsavelId)) {
                acoes.add(Acao.DEVOLVER);
                acoes.add(Acao.RESOLVER);
            }
            if (status != StatusChamado.RESOLVIDO) {
                acoes.add(Acao.MUDAR_PRIORIDADE);
            }
        }
        if (status == StatusChamado.RESOLVIDO && solicitanteId.equals(usuarioId)) {
            acoes.add(Acao.REABRIR);
        }
        return acoes;
    }

    private void exigirEmAtendimentoPor(Long atendenteId) {
        if (status != StatusChamado.EM_ATENDIMENTO) {
            throw new TransicaoInvalidaException("O chamado não está em atendimento");
        }
        if (!atendenteId.equals(responsavelId)) {
            throw new NaoResponsavelException();
        }
    }

    private void tocar() {
        atualizadoEm = Instant.now();
    }

    public Long getId() {
        return id;
    }

    public String getTitulo() {
        return titulo;
    }

    public String getDescricao() {
        return descricao;
    }

    public Prioridade getPrioridade() {
        return prioridade;
    }

    public StatusChamado getStatus() {
        return status;
    }

    public Long getSolicitanteId() {
        return solicitanteId;
    }

    public Long getResponsavelId() {
        return responsavelId;
    }

    public Instant getCriadoEm() {
        return criadoEm;
    }

    public Instant getAtualizadoEm() {
        return atualizadoEm;
    }

    public Instant getResolvidoEm() {
        return resolvidoEm;
    }
}
