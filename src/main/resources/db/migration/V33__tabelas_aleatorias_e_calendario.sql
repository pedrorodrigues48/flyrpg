-- Tabelas aleatórias de quem mestra: valem em todas as campanhas da pessoa
create table tabela_aleatoria (
    id         bigint generated always as identity primary key,
    usuario_id bigint not null references usuario (id) on delete cascade,
    nome       text   not null,
    texto      text   not null -- um resultado por linha, com a faixa do dado na frente se a pessoa quiser
);

create index tabela_por_usuario on tabela_aleatoria (usuario_id);

-- O calendário do mundo de cada campanha. Sem linha, o mestre ainda não montou
create table calendario (
    campanha_id bigint  primary key references campanha (id) on delete cascade,
    meses       jsonb   not null, -- [{"nome": "Degelo", "dias": 30}]
    semana      jsonb   not null, -- ["Primeirodia", ...]; vazia: este mundo não tem semana
    ano         integer not null, -- a data de hoje no mundo
    mes         integer not null,
    dia         integer not null
);

create table calendario_nota (
    id          bigint  generated always as identity primary key,
    campanha_id bigint  not null references campanha (id) on delete cascade,
    ano         integer not null,
    mes         integer not null,
    dia         integer not null,
    texto       text    not null,
    revelada    boolean not null default false -- escondida, só o mestre vê
);

create index nota_por_campanha on calendario_nota (campanha_id, ano, mes);
