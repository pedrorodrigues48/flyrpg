-- As sessões de uma campanha: agenda, resumo para a mesa e notas só do mestre
create table sessao (
    id             bigint generated always as identity primary key,
    campanha_id    bigint      not null references campanha (id) on delete cascade,
    titulo         text        not null,
    agendada_para  timestamptz,
    resumo         text        not null default '',
    notas_do_mestre text       not null default '',
    criado_em      timestamptz not null,
    atualizado_em  timestamptz not null
);

create index sessao_por_campanha on sessao (campanha_id, agendada_para desc);
