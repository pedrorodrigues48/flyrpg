-- A wiki da campanha: NPCs, lugares, facções e a linha do tempo (eventos).
-- O mestre decide o que os jogadores veem (revelada) e guarda segredos que só ele lê.
create table wiki_entrada (
    id              bigint generated always as identity primary key,
    campanha_id     bigint      not null references campanha (id) on delete cascade,
    tipo            text        not null, -- NPC, LUGAR, FACCAO ou EVENTO
    titulo          text        not null,
    texto           text        not null default '',
    notas_do_mestre text        not null default '',
    revelada        boolean     not null default false,
    quando          text        not null default '', -- só nos eventos: "Ano 1492, outono"
    ordem           integer,                         -- só nos eventos: posição na linha do tempo
    criado_em       timestamptz not null,
    atualizado_em   timestamptz not null
);

create index wiki_por_campanha on wiki_entrada (campanha_id, tipo, ordem);
