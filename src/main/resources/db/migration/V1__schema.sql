create table error_code (
    id               bigint generated always as identity primary key,
    code             varchar(20)  not null unique,
    title            varchar(120) not null,
    layer            varchar(20)  not null,
    flow_step        varchar(60)  not null,
    cause            text         not null,
    action           text         not null,
    customer_message varchar(300) not null
);

create table resolution_case (
    id         bigint generated always as identity primary key,
    error_code varchar(20) not null references error_code (code),
    symptom    text        not null,
    resolution text        not null,
    created_by varchar(50) not null,
    created_at timestamptz not null
);
create index resolution_case_error_code_idx on resolution_case (error_code, id desc);

-- The code and title are copied on purpose: history must not change when the catalog does.
create table diagnosis (
    id               bigint generated always as identity primary key,
    error_code       varchar(20)  not null,
    error_title      varchar(120) not null,
    masked_log       text         not null,
    summary          text         not null,
    likely_cause     text         not null,
    actions          text[]       not null,
    evidence         text[]       not null,
    customer_message text         not null,
    source           varchar(10)  not null,
    notice           varchar(30)  not null,
    total_tokens     integer,
    created_by       varchar(50)  not null,
    created_at       timestamptz  not null
);
create index diagnosis_created_at_idx on diagnosis (created_at desc);
