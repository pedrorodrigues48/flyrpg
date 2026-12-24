-- O baú do grupo: as moedas ficam aqui. Sem linha, o baú está vazio
create table bau (
    campanha_id bigint primary key references campanha (id) on delete cascade,
    pc integer not null default 0,
    pp integer not null default 0,
    pe integer not null default 0,
    po integer not null default 0,
    pl integer not null default 0
);

-- Uma linha por item, como em item_inventario
create table bau_item (
    id               bigint generated always as identity primary key,
    campanha_id      bigint           not null references campanha (id) on delete cascade,
    codigo           text             not null,
    nome             text             not null,
    categoria        text             not null,
    peso_unitario_lb double precision not null,
    quantidade       integer          not null check (quantidade > 0),
    cargas_gastas    integer          not null default 0, -- viajam com o item: guardar no baú não recarrega
    unique (campanha_id, codigo)
);

create table loja (
    id          bigint generated always as identity primary key,
    campanha_id bigint  not null references campanha (id) on delete cascade,
    nome        text    not null,
    descricao   text    not null,
    aberta      boolean not null default false, -- fechada, só o mestre vê
    compra_por  integer not null                -- quantos % do preço ela paga ao jogador; 0 = não compra
);

create index loja_por_campanha on loja (campanha_id);

create table loja_item (
    id               bigint generated always as identity primary key,
    loja_id          bigint  not null references loja (id) on delete cascade,
    codigo           text    not null,
    nome             text    not null,
    preco_quantidade integer not null,
    preco_moeda      text    not null,
    estoque          integer, -- nulo = não acaba
    unique (loja_id, codigo)
);
