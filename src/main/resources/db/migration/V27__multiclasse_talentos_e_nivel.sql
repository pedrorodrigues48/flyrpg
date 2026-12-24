-- As classes que vieram depois da primeira. A primeira continua em personagem.classe, e personagem.nivel é o total:
-- o nível na primeira é o total menos os destas. Quem tem uma classe só não tem linha aqui
create table classe_do_personagem (
    personagem_id        bigint not null references personagem (id) on delete cascade,
    posicao              int    not null check (posicao >= 0),
    classe               text   not null,
    nivel                int    not null check (nivel between 1 and 19),
    subclasse            text,
    dados_de_vida_gastos int    not null default 0 check (dados_de_vida_gastos >= 0),
    primary key (personagem_id, posicao)
);

-- Cada classe prepara a própria lista: a mesma magia pode estar nas duas
alter table magia_do_personagem add column classe text;
update magia_do_personagem m set classe = p.classe from personagem p where p.id = m.personagem_id;
alter table magia_do_personagem
    alter column classe set not null,
    drop constraint magia_do_personagem_pkey,
    add primary key (personagem_id, classe, magia);

-- Bruxo com outra classe que conjura tem os dois tipos de espaço
alter table espaco_de_magia_usado add column de_pacto boolean not null default false;
update espaco_de_magia_usado e set de_pacto = true from personagem p where p.id = e.personagem_id and p.classe = 'bruxo';
alter table espaco_de_magia_usado
    drop constraint espaco_de_magia_usado_pkey,
    add primary key (personagem_id, de_pacto, circulo);

-- Quem já existe continua subindo quando quiser (marcos), sem XP nem inspiração
alter table personagem
    add column inspiracao boolean not null default false,
    add column avanco     text    not null default 'MARCOS' check (avanco in ('MARCOS', 'XP')),
    add column xp         int     not null default 0 check (xp >= 0);

-- O código em conteudo, sem chave estrangeira: apagar o talento não quebra quem já usa
create table talento_do_personagem (
    personagem_id bigint not null references personagem (id) on delete cascade,
    talento       text   not null,
    primary key (personagem_id, talento)
);

-- Só o que a pessoa escolheu ou aprendeu; o que a raça e a classe dão, as regras sabem
create table idioma_do_personagem (
    personagem_id bigint not null references personagem (id) on delete cascade,
    idioma        text   not null, -- o código do SRD, ou o nome que a pessoa escreveu
    primary key (personagem_id, idioma)
);
create table ferramenta_do_personagem (
    personagem_id bigint not null references personagem (id) on delete cascade,
    ferramenta    text   not null,
    primary key (personagem_id, ferramenta)
);

-- Como o personagem estava antes de cada subida, para desfazer. Quem já existe só desfaz os níveis que ganhar daqui em diante
create table nivel_desfazivel (
    personagem_id bigint      not null references personagem (id) on delete cascade,
    nivel         int         not null, -- o nível a que chegou
    antes         jsonb       not null,
    criado_em     timestamptz not null default now(),
    primary key (personagem_id, nivel)
);
