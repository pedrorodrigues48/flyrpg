-- O que o personagem veste passa a morar na linha do item: assim qualquer item pode estar em uso
-- (um anel, um cinto), não só a armadura e o escudo
alter table item_inventario
    add column em_uso      boolean not null default false,
    add column sintonizado boolean not null default false;

update item_inventario i
   set em_uso = true
  from personagem p
 where p.id = i.personagem_id
   and (i.codigo = p.armadura_vestida or (p.com_escudo and i.codigo = 'escudo'));

alter table personagem
    drop column armadura_vestida,
    drop column com_escudo;
