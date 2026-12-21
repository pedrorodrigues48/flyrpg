-- O combate em andamento de uma campanha: um por vez. Os personagens do grupo entram só com a iniciativa
-- (PV e condições deles vêm da ficha); os monstros guardam o próprio PV e condições.
create table combate (
    id              bigint generated always as identity primary key,
    campanha_id     bigint      not null unique references campanha (id) on delete cascade,
    rodada          integer     not null,
    turno_atual_id  bigint,
    criado_em       timestamptz not null
);

create table combatente (
    id            bigint generated always as identity primary key,
    combate_id    bigint  not null references combate (id) on delete cascade,
    nome          text    not null,
    tipo          text    not null, -- MONSTRO ou PERSONAGEM
    personagem_id bigint references personagem (id) on delete set null,
    iniciativa    integer,
    modificador   integer not null default 0, -- o que soma ao d20 da iniciativa
    pv_atual      integer not null default 0,
    pv_maximo     integer not null default 0,
    classe_de_armadura integer not null default 10,
    condicoes     text    not null default '' -- códigos separados por vírgula
);

create index combatente_por_combate on combatente (combate_id);
