-- As moedas e o que o personagem está vestindo ficam no próprio personagem
alter table personagem
    add column pc               int     not null default 0,
    add column pp               int     not null default 0,
    add column pe               int     not null default 0,
    add column po               int     not null default 0,
    add column pl               int     not null default 0,
    add column armadura_vestida text, -- código da armadura, que precisa estar no inventário
    add column com_escudo       boolean not null default false;

-- Cada linha é um item com sua quantidade. O peso fica em libras, como no SRD:
-- a conversão pra quilos é só na hora de mostrar.
create table item_inventario (
    id               bigint generated always as identity primary key,
    personagem_id    bigint        not null references personagem (id) on delete cascade,
    codigo           text          not null, -- do SRD (corda-de-canhamo) ou proprio-...
    nome             text          not null,
    categoria        text          not null,
    peso_unitario_lb double precision not null,
    quantidade       int           not null check (quantidade > 0),
    unique (personagem_id, codigo)
);
