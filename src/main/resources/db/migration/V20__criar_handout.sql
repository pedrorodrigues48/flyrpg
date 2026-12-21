-- Handouts: cartas, pistas e imagens que o mestre mostra à mesa quando quiser
create table handout (
    id          bigint generated always as identity primary key,
    campanha_id bigint      not null references campanha (id) on delete cascade,
    titulo      text        not null,
    texto       text        not null default '',
    revelado    boolean     not null default false,
    revelado_em timestamptz,
    criado_em   timestamptz not null
);

create index handout_por_campanha on handout (campanha_id, id);

-- A imagem fica à parte para a lista de handouts não carregar os arquivos
create table handout_imagem (
    handout_id bigint primary key references handout (id) on delete cascade,
    tipo       text  not null,
    imagem     bytea not null
);
