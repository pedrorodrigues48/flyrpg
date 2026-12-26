-- A ficha do agente do OP. As escolhas e o que está marcado vão num documento só: quem confere é o motor de regras.
create table personagem_op (
    personagem_id bigint primary key references personagem (id) on delete cascade,
    ficha         jsonb not null,
    -- Como estava antes de cada passo de NEX, do mais antigo para o mais novo: é o que o "desfazer" devolve
    anteriores    jsonb not null default '[]'
);
