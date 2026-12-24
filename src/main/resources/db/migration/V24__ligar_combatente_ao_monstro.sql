-- O rastreador passa a saber qual é o monstro, para o mestre abrir a ficha e rolar as ações dele.
-- Combates que já estavam em andamento ficam sem a ligação: continuam funcionando, só sem os botões de ação.
alter table combatente add column conteudo_id bigint references conteudo (id) on delete set null;

create index combatente_por_conteudo on combatente (conteudo_id);
