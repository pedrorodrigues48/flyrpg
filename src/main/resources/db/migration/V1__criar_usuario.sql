-- Contas de quem usa o FlyRPG. O papel (mestre ou jogador) não fica aqui:
-- ele mora na campanha (tabela membro_campanha, na Etapa B).
create table usuario (
    id         bigint generated always as identity primary key,
    email      text        not null unique,
    senha_hash text        not null,
    nome       text        not null,
    criado_em  timestamptz not null
);
