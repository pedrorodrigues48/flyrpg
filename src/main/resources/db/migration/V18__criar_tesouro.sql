-- O registro de tesouros que o mestre entregou: a mesa vê o que cada um recebeu
create table tesouro_entregue (
    id             bigint generated always as identity primary key,
    campanha_id    bigint      not null references campanha (id) on delete cascade,
    personagem_id  bigint references personagem (id) on delete set null,
    personagem     text        not null, -- o nome na hora da entrega
    descricao      text        not null, -- "de onde veio", escrito pelo mestre
    entregue       text        not null, -- "50 po, 1× Corda de cânhamo"
    criado_em      timestamptz not null
);

create index tesouro_por_campanha on tesouro_entregue (campanha_id, criado_em desc);
