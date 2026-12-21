-- Os encontros que o mestre monta: monstros do SRD (por código) ou da campanha (por id), com quantidade
create table encontro (
    id          bigint generated always as identity primary key,
    campanha_id bigint      not null references campanha (id) on delete cascade,
    nome        text        not null,
    criado_em   timestamptz not null
);

create table encontro_criatura (
    id                bigint generated always as identity primary key,
    encontro_id       bigint  not null references encontro (id) on delete cascade,
    codigo_srd        text,
    monstro_proprio_id bigint references monstro_proprio (id) on delete cascade,
    quantidade        integer not null,
    check ((codigo_srd is null) <> (monstro_proprio_id is null))
);

create index encontro_por_campanha on encontro (campanha_id, criado_em desc);
