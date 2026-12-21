-- O chat da mesa: uma conversa por campanha
create table chat_mensagem (
    id          bigint generated always as identity primary key,
    campanha_id bigint      not null references campanha (id) on delete cascade,
    usuario_id  bigint      not null references usuario (id) on delete cascade,
    texto       text        not null,
    criado_em   timestamptz not null
);

create index chat_por_campanha on chat_mensagem (campanha_id, id desc);
