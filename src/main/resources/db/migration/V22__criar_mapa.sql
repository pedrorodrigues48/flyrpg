-- O mapa simples da mesa: fichas (tokens) numa grade fixa
create table mapa_ficha (
    id            bigint generated always as identity primary key,
    campanha_id   bigint   not null references campanha (id) on delete cascade,
    nome          text,
    personagem_id bigint   references personagem (id) on delete cascade,
    x             integer not null,
    y             integer not null,
    unique (campanha_id, x, y)
);

-- Cada personagem aparece no máximo uma vez no mapa da campanha
create unique index mapa_ficha_um_por_personagem on mapa_ficha (campanha_id, personagem_id)
    where personagem_id is not null;
