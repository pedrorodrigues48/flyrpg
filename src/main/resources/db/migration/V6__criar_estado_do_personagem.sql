-- O estado do personagem durante o jogo: PV temporários, testes contra a morte,
-- dados de vida gastos e exaustão
alter table personagem
    add column pv_temporario         int     not null default 0,
    add column sucessos_contra_morte int     not null default 0,
    add column falhas_contra_morte   int     not null default 0,
    add column morto                 boolean not null default false,
    add column dados_de_vida_gastos  int     not null default 0,
    add column exaustao              int     not null default 0 check (exaustao between 0 and 6);

-- As condições marcadas agora (ENVENENADO, CAIDO...). Na Etapa B, os monstros
-- do combate também vão ter as suas.
create table condicao_ativa (
    personagem_id bigint not null references personagem (id) on delete cascade,
    condicao      text   not null,
    primary key (personagem_id, condicao)
);
