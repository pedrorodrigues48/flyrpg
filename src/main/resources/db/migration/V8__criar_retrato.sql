-- O retrato do personagem: uma imagem pequena, uma por personagem
create table retrato (
    personagem_id bigint      primary key references personagem (id) on delete cascade,
    tipo          text        not null,
    imagem        bytea       not null,
    atualizado_em timestamptz not null
);
