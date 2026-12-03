package dev.henrique.chamados.comentario;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "comentario")
public class Comentario {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "chamado_id", nullable = false, updatable = false)
    private Long chamadoId;

    @Column(name = "autor_id", nullable = false, updatable = false)
    private Long autorId;

    @Column(nullable = false, length = 2000, updatable = false)
    private String texto;

    @Column(name = "criado_em", nullable = false, updatable = false)
    private Instant criadoEm;

    protected Comentario() {
    }

    public Comentario(Long chamadoId, Long autorId, String texto) {
        this.chamadoId = chamadoId;
        this.autorId = autorId;
        this.texto = texto;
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

    public String getTexto() {
        return texto;
    }

    public Instant getCriadoEm() {
        return criadoEm;
    }
}
