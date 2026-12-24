-- Como o conteúdo estava quando o mestre aprovou: é com isto que o FlyRPG vê o que mudou depois.
-- O que já estava aprovado conta como aprovado do jeito que está agora.
alter table conteudo_na_campanha add column aprovado_como jsonb;

update conteudo_na_campanha n
   set aprovado_como = jsonb_build_object('nome', c.nome, 'fonte', c.fonte, 'dados', c.dados, 'efeitos', c.efeitos)
  from conteudo c
 where c.id = n.conteudo_id and n.situacao = 'APROVADO';
