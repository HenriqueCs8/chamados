# Chamados

Sistema de chamados de suporte de TI. O funcionário abre o chamado, um atendente assume, os dois conversam por ali e o atendente fecha quando resolver. Back-end em Spring Boot e front em Angular.

Java 21, Spring Boot 4.1, Spring Security (JWT), PostgreSQL 17, Flyway, Angular 22, Angular Material, Testcontainers, Vitest e Docker.

## Rodando

```bash
cp .env.example .env
docker compose up --build
```

A tela abre em `http://localhost:4200`. Dá para entrar com o botão "Entrar como atendente" ou com `carla@exemplo.com` / `atendente123`. Contas de solicitante são criadas pela própria tela.

Testes:

```bash
cd api && mvn verify
cd frontend && npx ng test --watch=false
```

## Fluxo

| De | Para | Quem |
| --- | --- | --- |
| Aberto | Em atendimento | atendente que assume |
| Em atendimento | Resolvido | atendente responsável, descrevendo a solução |
| Em atendimento | Aberto | atendente responsável, devolvendo para a fila |
| Resolvido | Aberto | quem abriu o chamado |

Solicitante só vê os próprios chamados, atendente vê todos. Toda mudança de status, responsável ou prioridade vai para o histórico.

## Endpoints

Todos em `/api/v1`. Só cadastro e login não pedem token.

| Método | Caminho | Quem |
| --- | --- | --- |
| POST | `/usuarios`, `/auth/login` | público |
| GET | `/usuarios/me` | logado |
| GET | `/usuarios/atendentes` | atendente |
| GET / POST | `/chamados` | logado |
| GET | `/chamados/{id}` | dono ou atendente |
| POST | `/chamados/{id}/assumir`, `/devolver`, `/resolver` | atendente |
| POST | `/chamados/{id}/reabrir` | dono |
| PATCH | `/chamados/{id}/prioridade` | atendente |
| GET / POST | `/chamados/{id}/comentarios` | dono ou atendente |
| GET | `/chamados/{id}/historico` | dono ou atendente |

A listagem aceita `busca`, `status`, `prioridade`, `responsavelId`, `meus`, `ordenacao`, `page` e `size`.

## Alguns detalhes

- Dois atendentes assumindo o mesmo chamado ao mesmo tempo: o `@Version` deixa só o primeiro gravar e o segundo recebe 409. Tem teste com 10 atendentes simultâneos.
- As transições de status ficam na própria entidade `Chamado` (`assumir()`, `resolver()`...), então não tem como mudar o status por fora das regras.
- O detalhe do chamado já vem com `acoesPermitidas` para o usuário logado, e o front só mostra os botões dessa lista.
- No front, os filtros da lista ficam na URL e os formulários usam Signal Forms. Erro 400 da API aparece no campo certo.
- O Nginx serve o Angular e repassa `/api` para o back-end, então não precisa de CORS.

## Licença

MIT
