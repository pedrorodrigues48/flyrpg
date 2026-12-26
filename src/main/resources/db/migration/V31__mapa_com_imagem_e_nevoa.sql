-- O mapa de cada campanha: tamanho da grade e o que o mestre já revelou. Sem linha aqui, vale o padrão (20 por 15, sem névoa)
create table mapa (
    campanha_id bigint  primary key references campanha (id) on delete cascade,
    largura     integer not null,
    altura      integer not null,
    nevoa       boolean not null default false,
    reveladas   text    not null default '', -- uma casa por letra, linha por linha: 1 revelada, 0 escondida
    versao      integer not null default 0   -- sobe quando a imagem que alguém vê muda
);

-- A imagem inteira. Só o mestre recebe; com névoa, o jogador recebe outra, feita só das casas reveladas
create table mapa_imagem (
    campanha_id bigint  primary key references campanha (id) on delete cascade,
    tipo        text    not null,
    imagem      bytea   not null,
    largura     integer not null, -- em pixels
    altura      integer not null
);

-- Ficha de monstro: some junto com o combate
alter table mapa_ficha add column combatente_id bigint unique references combatente (id) on delete cascade;
alter table mapa_ficha add column tamanho integer not null default 1; -- em casas de lado: um monstro Grande ocupa 2 por 2
-- Uma casa pode ter duas fichas: a de quem saiu do combate, guardada para o desfazer, e outra por cima. Quem confere é a API
alter table mapa_ficha drop constraint mapa_ficha_campanha_id_x_y_key;
