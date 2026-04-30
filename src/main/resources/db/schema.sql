create table if not exists customer (
    customer_id serial primary key,
    name varchar(100) not null,
    address varchar(150) not null,
    phone varchar(30) not null,
    email varchar(100) not null
);

do $$
begin
    if not exists (select 1 from pg_constraint where conname = 'customer_email_format') then
        alter table customer add constraint customer_email_format check (email ~* '^[A-Z0-9._%+-]+@[A-Z0-9.-]+\.[A-Z]{2,}$');
    end if;
    if not exists (select 1 from pg_constraint where conname = 'customer_phone_format') then
        alter table customer add constraint customer_phone_format check (phone ~ '^[0-9+() -]{7,30}$');
    end if;
end;
$$;

create table if not exists adminaccess (
    access_id serial primary key,
    user_id varchar(30) unique not null,
    role_code varchar(10) not null,
    user_name varchar(100) not null,
    login_username varchar(60) unique not null,
    login_password varchar(120) not null,
    organization varchar(100) not null,
    access_level varchar(60) not null,
    access_status varchar(30) not null
);

do $$
begin
    if not exists (select 1 from pg_constraint where conname = 'adminaccess_role_valid') then
        alter table adminaccess add constraint adminaccess_role_valid check (role_code in ('ADM', 'WRK', 'CUS', 'INS', 'POL'));
    end if;
    if not exists (select 1 from pg_constraint where conname = 'adminaccess_status_valid') then
        alter table adminaccess add constraint adminaccess_status_valid check (access_status in ('Active', 'Disabled'));
    end if;
end;
$$;

create table if not exists vehicle (
    vehicle_id serial primary key,
    registration_number varchar(30) unique not null,
    make varchar(60) not null,
    model varchar(60) not null,
    year int not null,
    owner_id int references customer(customer_id)
);

do $$
begin
    if not exists (select 1 from pg_constraint where conname = 'vehicle_year_valid') then
        alter table vehicle add constraint vehicle_year_valid check (year between 1980 and extract(year from current_date)::int + 1);
    end if;
end;
$$;

create table if not exists person_role_detail (
    detail_id serial primary key,
    access_id int not null references adminaccess(access_id) on delete cascade,
    role_code varchar(10) not null,
    detail_key varchar(80) not null,
    detail_value varchar(200) not null,
    unique(access_id, detail_key)
);

create table if not exists police_user (
    police_user_id serial primary key,
    access_id int unique not null references adminaccess(access_id) on delete cascade,
    full_name varchar(100) not null,
    phone varchar(30) not null,
    email varchar(100) not null,
    address varchar(150) not null,
    badge_number varchar(60) not null,
    rank varchar(80) not null,
    station_name varchar(120) not null
);

create table if not exists workshop_staff (
    staff_id serial primary key,
    access_id int unique not null references adminaccess(access_id) on delete cascade,
    full_name varchar(100) not null,
    phone varchar(30) not null,
    email varchar(100) not null,
    address varchar(150) not null,
    workshop_name varchar(120) not null,
    specialization varchar(120) not null,
    years_experience int not null check (years_experience >= 0)
);

create table if not exists insurance_agent (
    agent_id serial primary key,
    access_id int unique not null references adminaccess(access_id) on delete cascade,
    full_name varchar(100) not null,
    phone varchar(30) not null,
    email varchar(100) not null,
    address varchar(150) not null,
    company_name varchar(120) not null,
    license_number varchar(80) not null,
    policy_specialization varchar(120) not null
);

create table if not exists servicerecord (
    service_id serial primary key,
    vehicle_id int references vehicle(vehicle_id),
    service_date date not null,
    service_type varchar(80) not null,
    description text,
    cost numeric(10, 2) not null
);

do $$
begin
    if not exists (select 1 from pg_constraint where conname = 'servicerecord_cost_valid') then
        alter table servicerecord add constraint servicerecord_cost_valid check (cost >= 0);
    end if;
end;
$$;

create table if not exists customerquery (
    query_id serial primary key,
    customer_id int references customer(customer_id),
    vehicle_id int references vehicle(vehicle_id),
    query_date date not null,
    query_text text not null,
    response_text text,
    status varchar(20) not null default 'Pending'
);

alter table customerquery
    add column if not exists status varchar(20) not null default 'Pending';

do $$
begin
    if not exists (select 1 from pg_constraint where conname = 'customerquery_status_valid') then
        alter table customerquery add constraint customerquery_status_valid check (status in ('Pending', 'Answered'));
    end if;
end;
$$;

create table if not exists policereport (
    report_id serial primary key,
    vehicle_id int references vehicle(vehicle_id),
    report_date date not null,
    report_type varchar(50) not null,
    description text,
    officer_name varchar(100) not null
);

do $$
begin
    if not exists (select 1 from pg_constraint where conname = 'policereport_type_valid') then
        alter table policereport add constraint policereport_type_valid check (report_type in ('Accident', 'Theft', 'Verification', 'Recovery', 'Other'));
    end if;
end;
$$;

create table if not exists violation (
    violation_id serial primary key,
    vehicle_id int references vehicle(vehicle_id),
    violation_date date not null,
    violation_type varchar(100) not null,
    fine_amount numeric(10, 2) not null,
    status varchar(20) not null
);

do $$
begin
    if not exists (select 1 from pg_constraint where conname = 'violation_fine_valid') then
        alter table violation add constraint violation_fine_valid check (fine_amount >= 0);
    end if;
    if not exists (select 1 from pg_constraint where conname = 'violation_status_valid') then
        alter table violation add constraint violation_status_valid check (status in ('Paid', 'Unpaid'));
    end if;
end;
$$;

create table if not exists insurancerecord (
    insurance_id serial primary key,
    vehicle_id int references vehicle(vehicle_id),
    provider_name varchar(100) not null,
    policy_number varchar(50) unique not null,
    start_date date not null,
    end_date date not null,
    insurance_status varchar(30) not null
);

do $$
begin
    if not exists (select 1 from pg_constraint where conname = 'insurance_dates_valid') then
        alter table insurancerecord add constraint insurance_dates_valid check (start_date < end_date);
    end if;
    if not exists (select 1 from pg_constraint where conname = 'insurance_status_valid') then
        alter table insurancerecord add constraint insurance_status_valid check (insurance_status in ('Active', 'Expired', 'Cancelled'));
    end if;
end;
$$;

create table if not exists insuranceclaim (
    claim_id serial primary key,
    customer_id int references customer(customer_id),
    vehicle_id int references vehicle(vehicle_id),
    report_date date not null,
    problem_type varchar(50) not null,
    description text not null,
    status varchar(30) not null default 'Submitted'
);

do $$
begin
    if not exists (select 1 from pg_constraint where conname = 'insuranceclaim_type_valid') then
        alter table insuranceclaim add constraint insuranceclaim_type_valid check (problem_type in ('Accident', 'Mechanical', 'Theft', 'Damage', 'Other'));
    end if;
    if not exists (select 1 from pg_constraint where conname = 'insuranceclaim_status_valid') then
        alter table insuranceclaim add constraint insuranceclaim_status_valid check (status in ('Submitted', 'Under Review', 'Closed'));
    end if;
end;
$$;

create or replace view vehicle_violation_summary as
select
    violation_id,
    vehicle_id,
    violation_date,
    violation_type,
    fine_amount,
    status
from violation;

create or replace view vehicle_owner_overview as
select
    v.registration_number,
    concat(v.year, ' ', v.make, ' ', v.model) as vehicle_name,
    c.name as owner_name,
    c.phone,
    coalesce(i.insurance_status, 'Unknown') as insurance_status,
    c.email
from vehicle v
join customer c on c.customer_id = v.owner_id
left join lateral (
    select insurance_status
    from insurancerecord
    where vehicle_id = v.vehicle_id
    order by
        case when insurance_status = 'Active' then 0 else 1 end,
        end_date desc,
        insurance_id desc
    limit 1
) i on true;

create or replace view insurance_tracking_overview as
select
    i.insurance_id,
    v.registration_number,
    concat(v.year, ' ', v.make, ' ', v.model) as vehicle_name,
    c.name as owner_name,
    i.provider_name,
    i.policy_number,
    i.start_date,
    i.end_date,
    i.insurance_status,
    i.vehicle_id
from insurancerecord i
join vehicle v on v.vehicle_id = i.vehicle_id
join customer c on c.customer_id = v.owner_id;

create or replace view police_vehicle_case_overview as
select
    v.vehicle_id,
    v.registration_number,
    concat(v.year, ' ', v.make, ' ', v.model) as vehicle_name,
    c.name as owner_name,
    c.phone,
    c.email,
    count(distinct pr.report_id) as report_count,
    count(distinct vi.violation_id) as violation_count,
    count(distinct vi.violation_id) filter (where lower(vi.status) = 'unpaid') as unpaid_violation_count
from vehicle v
join customer c on c.customer_id = v.owner_id
left join policereport pr on pr.vehicle_id = v.vehicle_id
left join violation vi on vi.vehicle_id = v.vehicle_id
group by v.vehicle_id, v.registration_number, v.year, v.make, v.model, c.name, c.phone, c.email;

create or replace view full_vehicle_details as
select
    v.vehicle_id,
    v.registration_number,
    v.make,
    v.model,
    v.year,
    c.customer_id,
    c.name as owner_name,
    c.address as owner_address,
    c.phone as owner_phone,
    c.email as owner_email,
    coalesce(i.insurance_status, 'Unknown') as insurance_status,
    i.provider_name,
    i.policy_number,
    i.start_date as insurance_start_date,
    i.end_date as insurance_end_date,
    max(sr.service_date) as last_service_date,
    count(distinct sr.service_id) as service_count,
    count(distinct pr.report_id) as police_report_count,
    count(distinct vi.violation_id) as violation_count,
    count(distinct vi.violation_id) filter (where vi.status = 'Unpaid') as unpaid_fine_count,
    bool_or(lower(pr.report_type) = 'theft') as theft_reported
from vehicle v
join customer c on c.customer_id = v.owner_id
left join insurancerecord i on i.vehicle_id = v.vehicle_id
left join servicerecord sr on sr.vehicle_id = v.vehicle_id
left join policereport pr on pr.vehicle_id = v.vehicle_id
left join violation vi on vi.vehicle_id = v.vehicle_id
group by
    v.vehicle_id, v.registration_number, v.make, v.model, v.year,
    c.customer_id, c.name, c.address, c.phone, c.email,
    i.insurance_status, i.provider_name, i.policy_number, i.start_date, i.end_date;

create or replace procedure register_violation(
    p_vehicle_id int,
    p_violation_date date,
    p_violation_type varchar,
    p_fine_amount numeric,
    p_status varchar,
    p_insert_only_if_missing boolean
)
language plpgsql
as $$
begin
    if p_insert_only_if_missing then
        if not exists (
            select 1
            from violation
            where vehicle_id = p_vehicle_id
              and violation_date = p_violation_date
              and violation_type = p_violation_type
        ) then
            insert into violation(vehicle_id, violation_date, violation_type, fine_amount, status)
            values (p_vehicle_id, p_violation_date, p_violation_type, p_fine_amount, p_status);
        end if;
    else
        insert into violation(vehicle_id, violation_date, violation_type, fine_amount, status)
        values (p_vehicle_id, p_violation_date, p_violation_type, p_fine_amount, p_status);
    end if;
end;
$$;

create or replace procedure update_violation_status(
    p_violation_id int,
    p_status varchar
)
language plpgsql
as $$
begin
    update violation
    set status = p_status
    where violation_id = p_violation_id;
end;
$$;

create or replace procedure grant_user_access(
    p_user_id varchar,
    p_role_code varchar,
    p_user_name varchar,
    p_login_username varchar,
    p_login_password varchar,
    p_organization varchar,
    p_access_level varchar,
    p_access_status varchar
)
language plpgsql
as $$
begin
    if not exists (select 1 from adminaccess where user_id = p_user_id) then
        insert into adminaccess(user_id, role_code, user_name, login_username, login_password, organization, access_level, access_status)
        values (p_user_id, p_role_code, p_user_name, p_login_username, p_login_password, p_organization, p_access_level, p_access_status);
    end if;
end;
$$;

create or replace procedure update_user_access(
    p_access_id int,
    p_user_id varchar,
    p_role_code varchar,
    p_user_name varchar,
    p_login_username varchar,
    p_login_password varchar,
    p_organization varchar,
    p_access_level varchar,
    p_access_status varchar
)
language plpgsql
as $$
begin
    update adminaccess
    set user_id = p_user_id,
        role_code = p_role_code,
        user_name = p_user_name,
        login_username = p_login_username,
        login_password = p_login_password,
        organization = p_organization,
        access_level = p_access_level,
        access_status = p_access_status
    where access_id = p_access_id;
end;
$$;

create or replace procedure delete_user_access(
    p_access_id int
)
language plpgsql
as $$
begin
    delete from adminaccess
    where access_id = p_access_id;
end;
$$;

create or replace procedure add_vehicle(
    p_registration_number varchar,
    p_make varchar,
    p_model varchar,
    p_year int,
    p_owner_id int
)
language plpgsql
as $$
begin
    if not exists (
        select 1
        from vehicle
        where registration_number = p_registration_number
    ) then
        insert into vehicle(registration_number, make, model, year, owner_id)
        values (p_registration_number, p_make, p_model, p_year, p_owner_id);
    end if;
end;
$$;

create or replace procedure update_vehicle(
    p_vehicle_id int,
    p_registration_number varchar,
    p_make varchar,
    p_model varchar,
    p_year int,
    p_owner_id int
)
language plpgsql
as $$
begin
    update vehicle
    set registration_number = p_registration_number,
        make = p_make,
        model = p_model,
        year = p_year,
        owner_id = p_owner_id
    where vehicle_id = p_vehicle_id;
end;
$$;

create or replace procedure log_service_record(
    p_vehicle_id int,
    p_service_date date,
    p_service_type varchar,
    p_description text,
    p_cost numeric
)
language plpgsql
as $$
begin
    insert into servicerecord(vehicle_id, service_date, service_type, description, cost)
    values (p_vehicle_id, p_service_date, p_service_type, p_description, p_cost);
end;
$$;

create or replace procedure add_customer_query(
    p_customer_id int,
    p_vehicle_id int,
    p_query_date date,
    p_query_text text,
    p_response_text text
)
language plpgsql
as $$
begin
    insert into customerquery(customer_id, vehicle_id, query_date, query_text, response_text, status)
    values (p_customer_id, p_vehicle_id, p_query_date, p_query_text, p_response_text,
            case when p_response_text is null or trim(p_response_text) = '' then 'Pending' else 'Answered' end);
end;
$$;

create or replace procedure respond_customer_query(
    p_query_id int,
    p_response_text text
)
language plpgsql
as $$
begin
    update customerquery
    set response_text = p_response_text,
        status = 'Answered'
    where query_id = p_query_id;
end;
$$;

create or replace procedure add_insurance_record(
    p_vehicle_id int,
    p_provider_name varchar,
    p_policy_number varchar,
    p_start_date date,
    p_end_date date,
    p_insurance_status varchar
)
language plpgsql
as $$
begin
    insert into insurancerecord(vehicle_id, provider_name, policy_number, start_date, end_date, insurance_status)
    values (p_vehicle_id, p_provider_name, p_policy_number, p_start_date, p_end_date, p_insurance_status);
end;
$$;

create or replace procedure update_insurance_record(
    p_insurance_id int,
    p_provider_name varchar,
    p_policy_number varchar,
    p_start_date date,
    p_end_date date,
    p_insurance_status varchar
)
language plpgsql
as $$
begin
    update insurancerecord
    set provider_name = p_provider_name,
        policy_number = p_policy_number,
        start_date = p_start_date,
        end_date = p_end_date,
        insurance_status = p_insurance_status
    where insurance_id = p_insurance_id;
end;
$$;

create or replace procedure create_customer_with_vehicle(
    p_name varchar,
    p_address varchar,
    p_phone varchar,
    p_email varchar,
    p_registration_number varchar,
    p_make varchar,
    p_model varchar,
    p_year int
)
language plpgsql
as $$
declare
    v_customer_id int;
begin
    insert into customer(name, address, phone, email)
    values (p_name, p_address, p_phone, p_email)
    returning customer_id into v_customer_id;

    insert into vehicle(registration_number, make, model, year, owner_id)
    values (p_registration_number, p_make, p_model, p_year, v_customer_id);
end;
$$;

create or replace function ensure_customer_has_vehicle()
returns trigger
language plpgsql
as $$
begin
    if not exists (
        select 1
        from vehicle
        where owner_id = new.customer_id
    ) then
        raise exception 'Each customer must own at least one vehicle.';
    end if;
    return new;
end;
$$;

drop trigger if exists customer_vehicle_required on customer;

create constraint trigger customer_vehicle_required
after insert or update on customer
deferrable initially deferred
for each row
execute function ensure_customer_has_vehicle();

create or replace procedure add_police_report(
    p_vehicle_id int,
    p_report_date date,
    p_report_type varchar,
    p_description text,
    p_officer_name varchar
)
language plpgsql
as $$
begin
    insert into policereport(vehicle_id, report_date, report_type, description, officer_name)
    values (p_vehicle_id, p_report_date, p_report_type, p_description, p_officer_name);
end;
$$;

create or replace procedure get_full_vehicle_details(
    p_search_text varchar,
    inout p_results refcursor
)
language plpgsql
as $$
begin
    open p_results for
        select *
        from full_vehicle_details
        where registration_number = p_search_text
           or vehicle_id::text = p_search_text;
end;
$$;
