-- Estrutura do sistema de senhas da Clínica Aroeira.
-- Nenhuma tabela guarda nome, CPF ou documento de paciente (LGPD).

create table unidade (
    id                    bigserial primary key,
    slug                  varchar(40)  not null unique,
    nome                  varchar(120) not null,
    demonstracao          boolean      not null default false,
    modo_prioridade       varchar(30)  not null default 'IMEDIATA'
        check (modo_prioridade in ('IMEDIATA', 'GUICHE_PREFERENCIAL')),
    intercalar_a_cada     integer      not null default 3 check (intercalar_a_cada between 1 and 20),
    limite_fila_preferencial integer   not null default 3 check (limite_fila_preferencial between 0 and 50),
    minutos_padrao_atendimento integer not null default 6 check (minutos_padrao_atendimento between 1 and 120),
    senha_area_hash       varchar(100)
);

create table horario_funcionamento (
    unidade_id  bigint   not null references unidade (id),
    dia_semana  smallint not null check (dia_semana between 1 and 7),
    abre        time     not null,
    fecha       time     not null,
    pico_ate    time,
    primary key (unidade_id, dia_semana),
    check (fecha > abre)
);

create table feriado (
    unidade_id bigint       not null references unidade (id),
    data       date         not null,
    descricao  varchar(120) not null,
    primary key (unidade_id, data)
);

create table servico (
    id          bigserial primary key,
    unidade_id  bigint       not null references unidade (id),
    codigo      varchar(30)  not null,
    nome        varchar(80)  not null,
    ativo       boolean      not null default true,
    ordem       integer      not null default 0,
    unique (unidade_id, codigo)
);

create table guiche (
    id            bigserial primary key,
    unidade_id    bigint      not null references unidade (id),
    numero        integer     not null check (numero > 0),
    preferencial  boolean     not null default false,
    ativo         boolean     not null default true,
    unique (unidade_id, numero)
);

create table usuario (
    id          bigserial primary key,
    unidade_id  bigint       not null references unidade (id),
    nome        varchar(80)  not null,
    email       varchar(160) not null unique,
    senha_hash  varchar(100) not null,
    papel       varchar(20)  not null check (papel in ('ADMIN', 'ATENDENTE')),
    ativo       boolean      not null default true,
    criado_em   timestamptz  not null default now()
);

create table token_renovacao (
    id          bigserial primary key,
    usuario_id  bigint      not null references usuario (id),
    hash        varchar(64) not null unique,
    expira_em   timestamptz not null,
    revogado    boolean     not null default false,
    criado_em   timestamptz not null default now()
);

create index token_renovacao_usuario_idx on token_renovacao (usuario_id);

create table contador_senha (
    unidade_id  bigint  not null references unidade (id),
    data_ref    date    not null,
    serie       char(1) not null check (serie in ('N', 'P')),
    ultimo      integer not null,
    primary key (unidade_id, data_ref, serie)
);

create table senha (
    id               bigserial primary key,
    unidade_id       bigint      not null references unidade (id),
    data_ref         date        not null,
    serie            char(1)     not null check (serie in ('N', 'P')),
    numero           integer     not null check (numero > 0),
    codigo           varchar(8)  not null,
    nivel            smallint    not null check (nivel between 0 and 3),
    token            varchar(32) not null unique,
    codigo_curto     varchar(4)  not null,
    estado           varchar(20) not null default 'EMITIDA'
        check (estado in ('EMITIDA', 'CHAMADA', 'EM_ATENDIMENTO', 'FINALIZADA', 'AUSENTE', 'CANCELADA')),
    emitida_em       timestamptz not null,
    chamada_em       timestamptz,
    atendimento_em   timestamptz,
    finalizada_em    timestamptz,
    ausente_em       timestamptz,
    cancelada_em     timestamptz,
    chamadas         integer     not null default 0,
    guiche_id        bigint references guiche (id),
    atendente_id     bigint references usuario (id),
    unique (unidade_id, data_ref, serie, numero),
    unique (unidade_id, data_ref, codigo_curto),
    -- nível 0 é a fila normal (série N); 1, 2 e 3 são a fila preferencial (série P)
    check ((serie = 'N' and nivel = 0) or (serie = 'P' and nivel > 0))
);

-- A chamada procura a próxima senha da fila na ordem desta chave.
create index senha_fila_idx on senha (unidade_id, data_ref, serie, nivel, emitida_em, id)
    where estado = 'EMITIDA';

-- Um guichê atende uma senha por vez.
create unique index senha_um_por_guiche_idx on senha (guiche_id)
    where estado in ('CHAMADA', 'EM_ATENDIMENTO');

create index senha_relatorio_idx on senha (unidade_id, data_ref);

create table senha_servico (
    senha_id    bigint not null references senha (id) on delete cascade,
    servico_id  bigint not null references servico (id),
    primary key (senha_id, servico_id)
);

create table senha_evento (
    id          bigserial primary key,
    senha_id    bigint      not null references senha (id) on delete cascade,
    tipo        varchar(30) not null,
    guiche_id   bigint references guiche (id),
    usuario_id  bigint references usuario (id),
    criado_em   timestamptz not null
);

create index senha_evento_guiche_idx on senha_evento (guiche_id, criado_em);

create table log_admin (
    id          bigserial primary key,
    usuario_id  bigint       not null references usuario (id),
    acao        varchar(60)  not null,
    detalhe     varchar(400) not null,
    criado_em   timestamptz  not null default now()
);
