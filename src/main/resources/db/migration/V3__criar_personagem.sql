-- O personagem guarda só o que o jogador escolheu e o que muda no jogo.
-- Modificadores, CA, perícias e PV máximo são calculados pelas regras.
create table personagem (
    id           bigint generated always as identity primary key,
    dono_id      bigint      not null references usuario (id) on delete cascade,
    sistema      text        not null default 'dnd5e',
    nome         text        not null,
    raca         text        not null, -- código do SRD: anao-da-colina
    classe       text        not null, -- guerreiro
    antecedente  text        not null, -- acolito
    nivel        int         not null check (nivel between 1 and 20),
    forca        int         not null,
    destreza     int         not null,
    constituicao int         not null,
    inteligencia int         not null,
    sabedoria    int         not null,
    carisma      int         not null,
    pv_base      int         not null, -- os dados de vida somados, sem a CON
    pv_atual     int         not null,
    criado_em    timestamptz not null
);

create index personagem_por_dono on personagem (dono_id);

-- As perícias em que o personagem é proficiente (de raça, classe e antecedente)
create table pericia_do_personagem (
    personagem_id bigint not null references personagem (id) on delete cascade,
    pericia       text   not null, -- FURTIVIDADE, PERCEPCAO...
    primary key (personagem_id, pericia)
);

-- Agora que o personagem existe, a rolagem pode apontar pra ele
alter table rolagem
    add constraint rolagem_personagem_fk
        foreign key (personagem_id) references personagem (id) on delete set null;

-- Os 4d6 dos atributos são rolados no servidor e guardados aqui. A criação do
-- personagem aponta pra uma rolagem destas, que só pode ser usada uma vez.
create table rolagem_de_atributos (
    id         bigint generated always as identity primary key,
    usuario_id bigint      not null references usuario (id) on delete cascade,
    valores    jsonb       not null,
    usada      boolean     not null default false,
    criado_em  timestamptz not null
);
