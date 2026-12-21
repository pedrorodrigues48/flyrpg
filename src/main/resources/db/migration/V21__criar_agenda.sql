-- Agenda da mesa: em que dia da semana e período cada membro pode jogar
create table disponibilidade (
    id          bigint generated always as identity primary key,
    campanha_id bigint not null references campanha (id) on delete cascade,
    usuario_id  bigint not null references usuario (id) on delete cascade,
    dia         text   not null,
    periodo     text   not null,
    unique (campanha_id, usuario_id, dia, periodo)
);
