-- Quem o mestre tira do combate fica guardado, para o desfazer poder trazer de volta
alter table combatente add column fora boolean not null default false;
-- A magia em que o monstro se concentra; a do personagem está na ficha dele
alter table combatente add column concentracao text;
-- Quantas rodadas faltam para cada condição: {"ENVENENADO": 3}. Sem número, fica até alguém tirar
alter table combatente add column duracoes jsonb not null default '{}';

-- O que aconteceu, em ordem. Fica depois do fim do combate, até o próximo começar
create table registro_do_combate (
    id               bigint generated always as identity primary key,
    campanha_id      bigint      not null references campanha (id) on delete cascade,
    combate_id       bigint      not null, -- sem chave estrangeira: o registro sobrevive ao combate
    rodada           integer     not null,
    texto_do_mestre  text        not null,
    texto_da_mesa    text, -- null: só o mestre vê
    antes            jsonb, -- como estava antes, para desfazer; null: não dá
    criado_em        timestamptz not null
);

create index registro_por_campanha on registro_do_combate (campanha_id, id);
