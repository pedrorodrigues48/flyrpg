-- O portal passa a ter mais de um sistema. Em personagem fica só o que todo personagem tem;
-- o que é da ficha de D&D vai para uma tabela dela. Nenhum valor muda.
create table personagem_dnd5e (
    personagem_id            bigint  primary key references personagem (id) on delete cascade,
    raca                     text    not null, -- código do SRD: anao-da-colina
    classe                   text    not null,
    antecedente              text    not null,
    nivel                    int     not null check (nivel between 1 and 20),
    forca                    int     not null,
    destreza                 int     not null,
    constituicao             int     not null,
    inteligencia             int     not null,
    sabedoria                int     not null,
    carisma                  int     not null,
    pv_base                  int     not null, -- os dados de vida somados, sem a CON
    pv_atual                 int     not null,
    pc                       int     not null default 0,
    pp                       int     not null default 0,
    pe                       int     not null default 0,
    po                       int     not null default 0,
    pl                       int     not null default 0,
    concentrando_em          text,
    pv_temporario            int     not null default 0,
    sucessos_contra_morte    int     not null default 0,
    falhas_contra_morte      int     not null default 0,
    morto                    boolean not null default false,
    dados_de_vida_gastos     int     not null default 0,
    exaustao                 int     not null default 0 check (exaustao between 0 and 6),
    subclasse                text,
    caracteristicas_na_conta boolean not null default true,
    inspiracao               boolean not null default false,
    avanco                   text    not null default 'MARCOS' check (avanco in ('MARCOS', 'XP')),
    xp                       int     not null default 0 check (xp >= 0)
);

insert into personagem_dnd5e (personagem_id, raca, classe, antecedente, nivel, forca, destreza, constituicao,
    inteligencia, sabedoria, carisma, pv_base, pv_atual, pc, pp, pe, po, pl, concentrando_em, pv_temporario,
    sucessos_contra_morte, falhas_contra_morte, morto, dados_de_vida_gastos, exaustao, subclasse,
    caracteristicas_na_conta, inspiracao, avanco, xp)
select id, raca, classe, antecedente, nivel, forca, destreza, constituicao,
    inteligencia, sabedoria, carisma, pv_base, pv_atual, pc, pp, pe, po, pl, concentrando_em, pv_temporario,
    sucessos_contra_morte, falhas_contra_morte, morto, dados_de_vida_gastos, exaustao, subclasse,
    caracteristicas_na_conta, inspiracao, avanco, xp
  from personagem where sistema = 'DND_5E';

alter table personagem
    drop column raca, drop column classe, drop column antecedente, drop column nivel,
    drop column forca, drop column destreza, drop column constituicao,
    drop column inteligencia, drop column sabedoria, drop column carisma,
    drop column pv_base, drop column pv_atual,
    drop column pc, drop column pp, drop column pe, drop column po, drop column pl,
    drop column concentrando_em, drop column pv_temporario,
    drop column sucessos_contra_morte, drop column falhas_contra_morte, drop column morto,
    drop column dados_de_vida_gastos, drop column exaustao, drop column subclasse,
    drop column caracteristicas_na_conta, drop column inspiracao, drop column avanco, drop column xp,
    -- Quem cria diz o sistema
    alter column sistema drop default;
