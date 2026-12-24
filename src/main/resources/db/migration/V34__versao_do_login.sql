-- Sobe um a cada troca de senha. O token leva o número de quando a pessoa entrou:
-- se ele não é mais o mesmo, aquele login caiu.
alter table usuario add column versao_do_login integer not null default 0;
