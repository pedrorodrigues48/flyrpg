-- Uma tabela só para tudo do compêndio: o SRD (copiado do código a cada vez que a API sobe)
-- e o que cada pessoa cria. O que é próprio de cada tipo vai em "dados" (JSON).
create table conteudo (
    id            bigint generated always as identity primary key,
    sistema       text        not null default 'DND_5E',
    tipo          text        not null check (tipo in
        ('RACA', 'CLASSE', 'SUBCLASSE', 'ANTECEDENTE', 'MAGIA', 'ITEM', 'MONSTRO', 'TALENTO')),
    codigo        text        not null, -- bola-de-fogo; os do usuário começam com proprio-
    nome          text        not null,
    origem        text        not null check (origem in ('SRD', 'USUARIO')),
    dono_id       bigint references usuario (id) on delete set null,
    fonte         text        not null default '', -- "SRD 5.1", ou o livro e a página, se a pessoa quiser
    dados         jsonb       not null,
    efeitos       jsonb       not null default '[]', -- o que muda números na ficha: lista fechada, ver Efeito
    -- Apagar só esconde: os personagens que já usam continuam achando pelo código
    apagado_em    timestamptz,
    criado_em     timestamptz not null default now(),
    atualizado_em timestamptz not null default now(),
    unique (sistema, tipo, codigo),
    check (origem = 'USUARIO' or dono_id is null)
);

create index conteudo_por_dono on conteudo (dono_id, tipo);

-- Em quais campanhas o conteúdo foi liberado. Só vale depois que o mestre aprova.
create table conteudo_na_campanha (
    id          bigint generated always as identity primary key,
    conteudo_id bigint      not null references conteudo (id) on delete cascade,
    campanha_id bigint      not null references campanha (id) on delete cascade,
    situacao    text        not null check (situacao in ('PENDENTE', 'APROVADO')),
    criado_em   timestamptz not null default now(),
    unique (conteudo_id, campanha_id)
);

create index conteudo_na_campanha_por_campanha on conteudo_na_campanha (campanha_id, situacao);

-- 1. Os monstros próprios: viram conteúdo do mestre, já liberado na campanha onde estavam
alter table conteudo add column monstro_antigo_id bigint;

insert into conteudo (tipo, codigo, nome, origem, dono_id, dados, criado_em, atualizado_em, monstro_antigo_id)
select 'MONSTRO', 'proprio-monstro-' || m.id, m.nome, 'USUARIO',
       (select mc.usuario_id from membro_campanha mc
         where mc.campanha_id = m.campanha_id and mc.papel = 'MESTRE' order by mc.id limit 1),
       jsonb_build_object(
           'tamanho', m.tamanho, 'tipo', m.tipo, 'alinhamento', m.alinhamento,
           'classeDeArmadura', m.classe_de_armadura, 'pv', m.pv, 'dadosDeVida', m.dados_de_vida,
           'deslocamento', m.deslocamento, 'nd', m.nd, 'acoes', m.acoes,
           'atributos', jsonb_build_object(
               'forca', m.forca, 'destreza', m.destreza, 'constituicao', m.constituicao,
               'inteligencia', m.inteligencia, 'sabedoria', m.sabedoria, 'carisma', m.carisma)),
       m.criado_em, m.criado_em, m.id
  from monstro_proprio m
 order by m.id;

insert into conteudo_na_campanha (conteudo_id, campanha_id, situacao, criado_em)
select c.id, m.campanha_id, 'APROVADO', m.criado_em
  from conteudo c join monstro_proprio m on m.id = c.monstro_antigo_id;

-- Os encontros passam a apontar para o conteúdo (a regra "um ou outro" sai junto com a coluna antiga)
alter table encontro_criatura add column conteudo_id bigint references conteudo (id);
update encontro_criatura ec set conteudo_id = c.id
  from conteudo c where c.monstro_antigo_id = ec.monstro_proprio_id;
alter table encontro_criatura drop column monstro_proprio_id;
alter table encontro_criatura add constraint encontro_criatura_um_monstro
    check ((codigo_srd is null) <> (conteudo_id is null));

alter table conteudo drop column monstro_antigo_id;
drop table monstro_proprio;

-- 2. Os itens próprios do inventário: um conteúdo para cada item diferente de cada pessoa.
-- O código passa a ser único no portal inteiro: o primeiro fica com o dele, os repetidos ganham um final.
create temporary table item_a_migrar on commit drop as
select min(i.id) as primeiro_id, p.dono_id, i.codigo as codigo_antigo, i.nome, i.peso_unitario_lb,
       case when row_number() over (partition by i.codigo order by min(i.id)) = 1
            then i.codigo else i.codigo || '-i' || min(i.id) end as codigo_novo
  from item_inventario i join personagem p on p.id = i.personagem_id
 where i.categoria = 'PROPRIO'
 group by p.dono_id, i.codigo, i.nome, i.peso_unitario_lb;

insert into conteudo (tipo, codigo, nome, origem, dono_id, dados)
select 'ITEM', codigo_novo, nome, 'USUARIO', dono_id,
       jsonb_build_object('categoria', 'PROPRIO', 'pesoEmLibras', peso_unitario_lb, 'preco', null)
  from item_a_migrar
 order by primeiro_id;

update item_inventario i set codigo = a.codigo_novo
  from item_a_migrar a, personagem p
 where p.id = i.personagem_id and i.categoria = 'PROPRIO'
   and a.dono_id = p.dono_id and a.codigo_antigo = i.codigo and a.nome = i.nome
   and a.peso_unitario_lb = i.peso_unitario_lb and a.codigo_novo <> i.codigo;
