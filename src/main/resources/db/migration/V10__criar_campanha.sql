-- A campanha e quem participa dela. O papel (mestre ou jogador) não é do
-- usuário: é da relação entre o usuário e a campanha.
create table campanha (
    id        bigint generated always as identity primary key,
    nome      text        not null,
    descricao text        not null default '',
    sistema   text        not null default 'DND_5E',
    criado_em timestamptz not null
);

create table membro_campanha (
    id            bigint generated always as identity primary key,
    campanha_id   bigint      not null references campanha (id) on delete cascade,
    usuario_id    bigint      not null references usuario (id) on delete cascade,
    papel         text        not null, -- MESTRE ou JOGADOR
    personagem_id bigint references personagem (id) on delete set null, -- o mestre não tem
    entrou_em     timestamptz not null,
    unique (campanha_id, usuario_id)
);

create index membro_por_usuario on membro_campanha (usuario_id);
