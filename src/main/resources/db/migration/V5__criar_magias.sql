-- A magia que o personagem está mantendo (só dá pra manter uma)
alter table personagem add column concentrando_em text;

-- Truques e magias preparadas (ou conhecidas), pelo código do SRD
create table magia_do_personagem (
    personagem_id bigint  not null references personagem (id) on delete cascade,
    magia         text    not null, -- bola-de-fogo
    truque        boolean not null,
    primary key (personagem_id, magia)
);

-- Só os espaços gastos: o máximo vem da tabela da classe e do nível
create table espaco_de_magia_usado (
    personagem_id bigint not null references personagem (id) on delete cascade,
    circulo       int    not null check (circulo between 1 and 9),
    usados        int    not null check (usados > 0),
    primary key (personagem_id, circulo)
);
