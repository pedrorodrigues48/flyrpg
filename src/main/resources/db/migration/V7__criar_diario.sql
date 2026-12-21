-- O diário do personagem: anotações livres do jogador
create table anotacao (
    id            bigint generated always as identity primary key,
    personagem_id bigint      not null references personagem (id) on delete cascade,
    titulo        text        not null,
    texto         text        not null,
    criado_em     timestamptz not null,
    atualizado_em timestamptz not null
);

create index anotacao_por_personagem on anotacao (personagem_id, criado_em desc);
