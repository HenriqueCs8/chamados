-- atendentes de exemplo, senha atendente123
INSERT INTO usuario (nome, email, senha_hash, perfil, criado_em) VALUES
    ('Carla Lima (TI)', 'carla@exemplo.com', '$2a$10$pXOsBJmsVpMpECgruUhQ..WF0jbjQOMIArajWapj/wCkUDnqjz2DW', 'ATENDENTE', now()),
    ('Diego Rocha (TI)', 'diego@exemplo.com', '$2a$10$pXOsBJmsVpMpECgruUhQ..WF0jbjQOMIArajWapj/wCkUDnqjz2DW', 'ATENDENTE', now());
