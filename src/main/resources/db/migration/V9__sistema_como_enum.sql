-- O sistema do personagem passa a ser o nome do enum Sistema (DND_5E), como as telas recebem
update personagem set sistema = 'DND_5E' where sistema = 'dnd5e';
alter table personagem alter column sistema set default 'DND_5E';
