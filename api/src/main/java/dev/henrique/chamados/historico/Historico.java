package dev.henrique.chamados.historico;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "historico")
public class Historico {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "chamado_id", nullable = false, updatable = false)
    private Long chamadoId;

    @Column(name = "autor_id", nullable = false, updatable = false)
    private Long autorId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 12, updatable = false)
    private CampoHistorico campo;

    @Column(name = "valor_anterior", length = 120, updatable = false)
    private String valorAnterior;

    @Column(name = "valor_novo", length = 120, updatable = false)
    private String valorNovo;

    @Column(name = "criado_em", nullable = false, updatable = false)
    private Instant criadoEm;

    protected Historico() {
    }

    public Historico(Long chamadoId, Long autorId, CampoHistorico campo, String valorAnterior, String valorNovo) {
        this.chamadoId = chamadoId;
        this.autorId = autorId;
        this.campo = campo;
        this.valorAnterior = valorAnterior;
        this.valorNovo = valorNovo;
        this.criadoEm = Instant.now();
    }

    public Long getId() {
        return id;
    }

    public Long getChamadoId() {
        return chamadoId;
    }

    public Long getAutorId() {
        return autorId;
    }

    public CampoHistorico getCampo() {
        return campo;
    }

    public String getValorAnterior() {
        return valorAnterior;
    }

    public String getValorNovo() {
        return valorNovo;
    }

    public Instant getCriadoEm() {
        return criadoEm;
    }
}
