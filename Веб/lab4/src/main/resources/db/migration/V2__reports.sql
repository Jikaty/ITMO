



create table compare_report (
                                id bigserial primary key,
                                owner_id bigint not null references app_user(id),
                                version_a_id bigint not null references area_version(id),
                                version_b_id bigint not null references area_version(id),
                                radius double precision not null check (radius in (1,1.5,2,2.5,3)),
                                created_at timestamptz not null,
                                hit_in_both_count integer not null,
                                miss_in_both_count integer not null,
                                miss_to_hit_count integer not null,
                                hit_to_miss_count integer not null,
                                check (version_a_id <> version_b_id),
                                check (hit_in_both_count + miss_in_both_count + miss_to_hit_count + hit_to_miss_count = 189)
);

create index report_owner on compare_report(owner_id, created_at desc);

create table changed_point (
                               report_id bigint not null references compare_report(id) on delete cascade,
                               x integer not null,
                               y double precision not null,
                               hit_b boolean not null,
                               primary key(report_id, x, y)
);

create table report_clear (
                              owner_id bigint primary key references app_user(id),
                              cleared_at timestamptz not null
);