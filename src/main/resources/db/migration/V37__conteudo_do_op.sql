-- O conteúdo próprio do OP usa a mesma tabela. Os tipos de cada sistema não se misturam.
alter table conteudo drop constraint conteudo_tipo_check;
alter table conteudo add constraint conteudo_tipo_check check (
    sistema = 'DND_5E' and tipo in ('RACA', 'CLASSE', 'SUBCLASSE', 'ANTECEDENTE', 'MAGIA', 'ITEM', 'MONSTRO', 'TALENTO')
    or sistema = 'OP' and tipo in ('ORIGEM', 'PODER', 'TRILHA', 'RITUAL', 'ARMA', 'EQUIPAMENTO', 'AMEACA'));
