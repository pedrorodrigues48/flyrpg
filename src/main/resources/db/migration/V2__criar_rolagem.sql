-- Histórico de rolagens. Os dados de cada rolagem vão em JSON:
-- [{"faces":20,"valor":17,"sinal":1,"descartado":false}, ...]
create table rolagem (
    id            bigint generated always as identity primary key,
    usuario_id    bigint      not null references usuario (id) on delete cascade,
    personagem_id bigint, -- ganha a chave estrangeira quando a tabela personagem existir
    descricao     text,
    expressao     text        not null,
    modo          text        not null,
    dados         jsonb       not null,
    bonus         int         not null,
    total         int         not null,
    criado_em     timestamptz not null
);

-- O histórico é sempre lido "as últimas do usuário, da mais nova pra mais velha"
create index rolagem_por_usuario on rolagem (usuario_id, criado_em desc);
