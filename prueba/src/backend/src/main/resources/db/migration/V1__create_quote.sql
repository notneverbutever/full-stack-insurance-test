-- T1.2: quotes (S1.2). Review columns arrive with T1.5.
create table quote (
    id              bigint generated always as identity primary key,
    business_name   varchar(200)  not null check (length(btrim(business_name)) between 1 and 200),
    business_type   varchar(20)   not null check (business_type in ('OFFICE', 'RETAIL_SHOP', 'RESTAURANT', 'WORKSHOP')),
    insured_value   numeric(12,2) not null check (insured_value between 10000.00 and 2000000.00),
    start_date      date          not null,
    term_end        date          not null check (term_end > start_date),
    annual_premium  numeric(12,2) not null check (annual_premium >= 150.00),
    created_by      varchar(200)  not null check (length(btrim(created_by)) between 1 and 200),
    created_on      date          not null,
    last_valid_date date          not null check (last_valid_date = created_on + 29),
    created_at      timestamptz   not null
);

-- Quote list: newest created first (S1.4)
create index quote_created_at_idx on quote (created_at desc, id desc);
