-- A subclasse escolhida: o código em conteudo, do SRD ou criada por alguém. Sem chave estrangeira,
-- como nas magias e nos itens: quem já usa continua com ela mesmo se for apagada
alter table personagem
    add column subclasse               text,
    add column caracteristicas_na_conta boolean not null default true;

-- Quem já existia abre com os mesmos números: o que a classe dá sozinha só entra quando a pessoa aceitar
update personagem set caracteristicas_na_conta = false;

-- O que foi escolhido em cada característica (estilo de luta, especialização, invocações...)
create table escolha_do_personagem (
    personagem_id  bigint not null references personagem (id) on delete cascade,
    caracteristica text   not null, -- "guerreiro/estilo-de-luta"
    opcao          text   not null,
    posicao        int    not null,
    primary key (personagem_id, caracteristica, opcao)
);

-- Usos gastos e o que está ativo agora (a Fúria). O que está cheio e parado não tem linha
create table uso_de_caracteristica (
    personagem_id  bigint  not null references personagem (id) on delete cascade,
    caracteristica text    not null,
    gastos         int     not null default 0 check (gastos >= 0),
    ativa          boolean not null default false,
    primary key (personagem_id, caracteristica)
);
