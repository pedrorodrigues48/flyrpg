-- Os monstros que o mestre cria para a campanha dele
create table monstro_proprio (
    id             bigint generated always as identity primary key,
    campanha_id    bigint      not null references campanha (id) on delete cascade,
    nome           text        not null,
    tamanho        text        not null,
    tipo           text        not null,
    alinhamento    text        not null default '',
    classe_de_armadura integer not null,
    pv             integer     not null,
    dados_de_vida  text        not null default '',
    deslocamento   integer     not null,
    forca          integer     not null,
    destreza       integer     not null,
    constituicao   integer     not null,
    inteligencia   integer     not null,
    sabedoria      integer     not null,
    carisma        integer     not null,
    nd             text        not null,
    acoes          text        not null default '',
    criado_em      timestamptz not null
);

create index monstro_proprio_por_campanha on monstro_proprio (campanha_id, nome);
