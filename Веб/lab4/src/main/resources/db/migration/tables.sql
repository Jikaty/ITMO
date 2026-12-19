

create table app_user (
    id            bigserial primary key,
    username      varchar(64)  not null unique,
    password_hash varchar(255) not null,
    role          varchar(16)  not null,
    display_name  varchar(128) not null,
    created_at    timestamptz  not null default now()
);

create table area_draft (
    id           bigint primary key,
    offset_x     double precision not null,
    offset_y     double precision not null,
    rotation_deg double precision not null,
    lock_version bigint           not null,
    updated_at   timestamptz      not null,
    updated_by   varchar(64)
);

create table area_version (
    id           bigserial primary key,
    version_no   integer          not null unique,
    offset_x     double precision not null,
    offset_y     double precision not null,
    rotation_deg double precision not null,
    published_at timestamptz      not null,
    published_by varchar(64)      not null
);

create table check_result (
    id              bigserial primary key,
    user_id         bigint           not null references app_user (id),
    area_version_id bigint           not null references area_version (id),
    x               integer          not null,
    y               double precision not null,
    r               double precision not null,
    hit             boolean          not null,
    created_at      timestamptz      not null,
    duration_micros bigint           not null,
    batch_id        uuid
);

create index idx_check_user_created on check_result (user_id, created_at desc);
create index idx_check_user_hit on check_result (user_id, hit);
create index idx_check_area_version on check_result (area_version_id);

create table idempotency_record (
    id            bigserial primary key,
    user_id       bigint       not null references app_user (id),
    idem_key      varchar(128) not null,
    request_hash  varchar(64)  not null,
    response_json text         not null,
    created_at    timestamptz  not null,
    constraint uq_idem_user_key unique (user_id, idem_key)
);

create index idx_idem_created on idempotency_record (created_at);

insert into app_user (username, password_hash, role, display_name)
values ('admin',
        'pbkdf2$120000$bGFiMy1hZG1pbg==$8H6WtmAFWb+ySiRU/LnLBDKCqhbGi2MkfNDSOiOsVQg=',
        'ADMIN', 'Администратор'),
       ('student',
        'pbkdf2$120000$bGFiMy1zdHVkZW50$ItThPKE6aBaO4Qo0ArT+waMU/Z4TOO26MshCnh6Bg04=',
        'USER', 'Студент');

insert into area_draft (id, offset_x, offset_y, rotation_deg, lock_version, updated_at, updated_by)
values (1, 0, 0, 0, 0, now(), 'system');

insert into area_version (version_no, offset_x, offset_y, rotation_deg, published_at, published_by)
values (0, 0, 0, 0, now(), 'system');
