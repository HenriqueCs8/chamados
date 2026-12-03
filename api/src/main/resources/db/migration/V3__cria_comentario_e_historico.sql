CREATE TABLE comentario (
    id          BIGSERIAL     PRIMARY KEY,
    chamado_id  BIGINT        NOT NULL,
    autor_id    BIGINT        NOT NULL,
    texto       VARCHAR(2000) NOT NULL,
    criado_em   TIMESTAMPTZ   NOT NULL,
    CONSTRAINT fk_comentario_chamado FOREIGN KEY (chamado_id) REFERENCES chamado (id),
    CONSTRAINT fk_comentario_autor FOREIGN KEY (autor_id) REFERENCES usuario (id)
);

CREATE INDEX ix_comentario_chamado ON comentario (chamado_id, criado_em);

CREATE TABLE historico (
    id              BIGSERIAL    PRIMARY KEY,
    chamado_id      BIGINT       NOT NULL,
    autor_id        BIGINT       NOT NULL,
    campo           VARCHAR(12)  NOT NULL,
    valor_anterior  VARCHAR(120),
    valor_novo      VARCHAR(120),
    criado_em       TIMESTAMPTZ  NOT NULL,
    CONSTRAINT fk_historico_chamado FOREIGN KEY (chamado_id) REFERENCES chamado (id),
    CONSTRAINT fk_historico_autor FOREIGN KEY (autor_id) REFERENCES usuario (id),
    CONSTRAINT ck_historico_campo CHECK (campo IN ('STATUS', 'RESPONSAVEL', 'PRIORIDADE'))
);

CREATE INDEX ix_historico_chamado ON historico (chamado_id, criado_em);
