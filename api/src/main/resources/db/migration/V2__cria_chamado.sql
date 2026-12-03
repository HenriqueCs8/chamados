CREATE TABLE chamado (
    id              BIGSERIAL    PRIMARY KEY,
    titulo          VARCHAR(120) NOT NULL,
    descricao       TEXT         NOT NULL,
    prioridade      VARCHAR(5)   NOT NULL,
    status          VARCHAR(15)  NOT NULL,
    solicitante_id  BIGINT       NOT NULL,
    responsavel_id  BIGINT,
    version         BIGINT       NOT NULL DEFAULT 0,
    criado_em       TIMESTAMPTZ  NOT NULL,
    atualizado_em   TIMESTAMPTZ  NOT NULL,
    resolvido_em    TIMESTAMPTZ,
    CONSTRAINT fk_chamado_solicitante FOREIGN KEY (solicitante_id) REFERENCES usuario (id),
    CONSTRAINT fk_chamado_responsavel FOREIGN KEY (responsavel_id) REFERENCES usuario (id),
    CONSTRAINT ck_chamado_prioridade CHECK (prioridade IN ('BAIXA', 'MEDIA', 'ALTA')),
    CONSTRAINT ck_chamado_status CHECK (status IN ('ABERTO', 'EM_ATENDIMENTO', 'RESOLVIDO')),
    -- aberto não tem responsável, os outros status sempre têm
    CONSTRAINT ck_chamado_responsavel CHECK ((status = 'ABERTO') = (responsavel_id IS NULL)),
    CONSTRAINT ck_chamado_resolvido_em CHECK ((status = 'RESOLVIDO') = (resolvido_em IS NOT NULL))
);

CREATE INDEX ix_chamado_fila ON chamado (status, prioridade, criado_em);
CREATE INDEX ix_chamado_solicitante ON chamado (solicitante_id);
CREATE INDEX ix_chamado_responsavel ON chamado (responsavel_id);
