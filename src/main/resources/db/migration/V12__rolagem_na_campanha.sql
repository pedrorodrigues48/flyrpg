-- A rolagem feita numa campanha aparece para a mesa. A secreta, só para o mestre.
alter table rolagem add column campanha_id bigint references campanha (id) on delete set null;
alter table rolagem add column secreta boolean not null default false;

create index rolagem_por_campanha on rolagem (campanha_id, criado_em desc);
