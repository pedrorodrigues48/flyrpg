-- O código que o mestre manda para os jogadores entrarem. Gerar outro
-- invalida o anterior, então um código basta por campanha.
alter table campanha add column codigo_convite text;
update campanha set codigo_convite = upper(substr(md5(random()::text), 1, 8));
alter table campanha alter column codigo_convite set not null;
alter table campanha add constraint campanha_codigo_unico unique (codigo_convite);
