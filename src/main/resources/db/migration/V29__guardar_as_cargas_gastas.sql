-- Quantas cargas do item mágico já foram gastas. O total está no catálogo.
alter table item_inventario add column cargas_gastas integer not null default 0 check (cargas_gastas >= 0);
