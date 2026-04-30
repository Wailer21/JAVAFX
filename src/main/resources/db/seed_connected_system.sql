begin;

-- Baseline staff and role accounts. The UI does not expose these passwords.
insert into adminaccess(user_id, role_code, user_name, login_username, login_password, organization, access_level, access_status)
values
    ('ADM-001', 'ADM', 'Masebelisoa Nthimo', 'admin', 'admin123', 'Vehicle System HQ', 'Full Control', 'Active'),
    ('WRK-210', 'WRK', 'Thuso Tsolo', 'workshop', 'workshop123', 'Khotso Workshop', 'Workshop Access', 'Active'),
    ('WRK-211', 'WRK', 'Mamello Radebe', 'mamello.workshop', 'workshop123', 'Maseru Auto Care', 'Workshop Access', 'Active'),
    ('INS-080', 'INS', 'Boitumelo Sello', 'insurance', 'insurance123', 'Basotho Insurance', 'Insurance Access', 'Active'),
    ('INS-081', 'INS', 'Neo Motseki', 'neo.insure', 'insurance123', 'Maluti Cover', 'Insurance Access', 'Active'),
    ('POL-104', 'POL', 'Khotso Mofokeng', 'police', 'police123', 'Lesotho Mounted Police Service', 'Police Access', 'Active'),
    ('POL-105', 'POL', 'Lineo Khumalo', 'lineo.police', 'police123', 'Maseru Central Police', 'Police Access', 'Active')
on conflict (user_id) do update
set role_code = excluded.role_code,
    user_name = excluded.user_name,
    login_username = excluded.login_username,
    login_password = excluded.login_password,
    organization = excluded.organization,
    access_level = excluded.access_level,
    access_status = excluded.access_status;

insert into workshop_staff(access_id, full_name, phone, email, address, workshop_name, specialization, years_experience)
select access_id, 'Thuso Tsolo', '+266 5870 2100', 'thuso.tsolo@gmail.com', 'Ha Thetsane, Maseru', 'Khotso Workshop', 'Engine diagnostics', 8
from adminaccess where user_id = 'WRK-210'
on conflict (access_id) do update
set workshop_name = excluded.workshop_name,
    specialization = excluded.specialization,
    years_experience = excluded.years_experience;

insert into workshop_staff(access_id, full_name, phone, email, address, workshop_name, specialization, years_experience)
select access_id, 'Mamello Radebe', '+266 5870 2110', 'mamello.radebe@outlook.com', 'Qoaling, Maseru', 'Maseru Auto Care', 'Suspension and brakes', 5
from adminaccess where user_id = 'WRK-211'
on conflict (access_id) do update
set workshop_name = excluded.workshop_name,
    specialization = excluded.specialization,
    years_experience = excluded.years_experience;

insert into insurance_agent(access_id, full_name, phone, email, address, company_name, license_number, policy_specialization)
select access_id, 'Boitumelo Sello', '+266 5880 0800', 'boitumelo.sello@gmail.com', 'Cathedral Area, Maseru', 'Basotho Insurance', 'LIC-INS-080', 'Private vehicle comprehensive cover'
from adminaccess where user_id = 'INS-080'
on conflict (access_id) do update
set company_name = excluded.company_name,
    license_number = excluded.license_number,
    policy_specialization = excluded.policy_specialization;

insert into insurance_agent(access_id, full_name, phone, email, address, company_name, license_number, policy_specialization)
select access_id, 'Neo Motseki', '+266 5880 0810', 'neo.motseki@yahoo.com', 'Lithabaneng, Maseru', 'Maluti Cover', 'LIC-INS-081', 'Commercial vehicle cover'
from adminaccess where user_id = 'INS-081'
on conflict (access_id) do update
set company_name = excluded.company_name,
    license_number = excluded.license_number,
    policy_specialization = excluded.policy_specialization;

insert into police_user(access_id, full_name, phone, email, address, badge_number, rank, station_name)
select access_id, 'Khotso Mofokeng', '+266 5890 1040', 'khotso.mofokeng@police.ls', 'Maseru Central, Maseru', 'LMPS-104', 'Inspector', 'Maseru Central Police'
from adminaccess where user_id = 'POL-104'
on conflict (access_id) do update
set badge_number = excluded.badge_number,
    rank = excluded.rank,
    station_name = excluded.station_name;

insert into police_user(access_id, full_name, phone, email, address, badge_number, rank, station_name)
select access_id, 'Lineo Khumalo', '+266 5890 1050', 'lineo.khumalo@police.ls', 'Ha Hoohlo, Maseru', 'LMPS-105', 'Sergeant', 'Maseru Central Police'
from adminaccess where user_id = 'POL-105'
on conflict (access_id) do update
set badge_number = excluded.badge_number,
    rank = excluded.rank,
    station_name = excluded.station_name;

-- Customers and vehicles are inserted together because each customer must own at least one vehicle.
do $$
declare
    v_customer_id int;
begin
    if not exists (select 1 from customer where email = 'thabo.mokoena@gmail.com') then
        insert into customer(name, address, phone, email)
        values ('Thabo Mokoena', 'Ha Abia, Maseru', '+266 5800 1122', 'thabo.mokoena@gmail.com')
        returning customer_id into v_customer_id;
    else
        select customer_id into v_customer_id from customer where email = 'thabo.mokoena@gmail.com' limit 1;
    end if;
    insert into vehicle(registration_number, make, model, year, owner_id)
    values ('A 1234 LS', 'Toyota', 'Corolla', 2020, v_customer_id)
    on conflict (registration_number) do update set owner_id = excluded.owner_id;

    if not exists (select 1 from customer where email = 'lerato.letsie@yahoo.com') then
        insert into customer(name, address, phone, email)
        values ('Lerato Letsie', 'Mafeteng Town', '+266 5811 2233', 'lerato.letsie@yahoo.com')
        returning customer_id into v_customer_id;
    else
        select customer_id into v_customer_id from customer where email = 'lerato.letsie@yahoo.com' limit 1;
    end if;
    insert into vehicle(registration_number, make, model, year, owner_id)
    values ('B 2456 LS', 'Volkswagen', 'Polo', 2019, v_customer_id)
    on conflict (registration_number) do update set owner_id = excluded.owner_id;

    if not exists (select 1 from customer where email = 'mpho.mohapi@outlook.com') then
        insert into customer(name, address, phone, email)
        values ('Mpho Mohapi', 'Maputsoe, Leribe', '+266 5822 3344', 'mpho.mohapi@outlook.com')
        returning customer_id into v_customer_id;
    else
        select customer_id into v_customer_id from customer where email = 'mpho.mohapi@outlook.com' limit 1;
    end if;
    insert into vehicle(registration_number, make, model, year, owner_id)
    values ('C 3678 LS', 'Nissan', 'NP200', 2021, v_customer_id)
    on conflict (registration_number) do update set owner_id = excluded.owner_id;

    if not exists (select 1 from customer where email = 'palesa.ramohloli@gmail.com') then
        insert into customer(name, address, phone, email)
        values ('Palesa Ramohloli', 'Berea, Teyateyaneng', '+266 5833 4455', 'palesa.ramohloli@gmail.com')
        returning customer_id into v_customer_id;
    else
        select customer_id into v_customer_id from customer where email = 'palesa.ramohloli@gmail.com' limit 1;
    end if;
    insert into vehicle(registration_number, make, model, year, owner_id)
    values ('D 4890 LS', 'Ford', 'Ranger', 2022, v_customer_id)
    on conflict (registration_number) do update set owner_id = excluded.owner_id;

    if not exists (select 1 from customer where email = 'neo.ralebitso@yahoo.com') then
        insert into customer(name, address, phone, email)
        values ('Neo Ralebitso', 'Roma, Maseru', '+266 5844 5566', 'neo.ralebitso@yahoo.com')
        returning customer_id into v_customer_id;
    else
        select customer_id into v_customer_id from customer where email = 'neo.ralebitso@yahoo.com' limit 1;
    end if;
    insert into vehicle(registration_number, make, model, year, owner_id)
    values ('E 5021 LS', 'Honda', 'Fit', 2018, v_customer_id)
    on conflict (registration_number) do update set owner_id = excluded.owner_id;
end $$;

insert into adminaccess(user_id, role_code, user_name, login_username, login_password, organization, access_level, access_status)
select 'CUS-' || lpad(customer_id::text, 3, '0'), 'CUS', name, email, 'customer123', 'Customer Portal', 'Customer Access', 'Active'
from customer
where email in (
    'thabo.mokoena@gmail.com',
    'lerato.letsie@yahoo.com',
    'mpho.mohapi@outlook.com',
    'palesa.ramohloli@gmail.com',
    'neo.ralebitso@yahoo.com'
)
on conflict (user_id) do update
set user_name = excluded.user_name,
    login_username = excluded.login_username,
    login_password = excluded.login_password,
    organization = excluded.organization,
    access_level = excluded.access_level,
    access_status = excluded.access_status;

-- Insurance policies.
insert into insurancerecord(vehicle_id, provider_name, policy_number, start_date, end_date, insurance_status)
select vehicle_id, 'Basotho Cover', 'POL-A1234-2026', date '2026-01-01', date '2026-12-31', 'Active'
from vehicle where registration_number = 'A 1234 LS'
on conflict (policy_number) do update set insurance_status = excluded.insurance_status, end_date = excluded.end_date;

insert into insurancerecord(vehicle_id, provider_name, policy_number, start_date, end_date, insurance_status)
select vehicle_id, 'Maluti Cover', 'POL-B2456-2026', date '2026-02-10', date '2026-11-10', 'Active'
from vehicle where registration_number = 'B 2456 LS'
on conflict (policy_number) do update set insurance_status = excluded.insurance_status, end_date = excluded.end_date;

insert into insurancerecord(vehicle_id, provider_name, policy_number, start_date, end_date, insurance_status)
select vehicle_id, 'Basotho Cover', 'POL-C3678-2025', date '2025-01-15', date '2026-01-15', 'Expired'
from vehicle where registration_number = 'C 3678 LS'
on conflict (policy_number) do update set insurance_status = excluded.insurance_status, end_date = excluded.end_date;

insert into insurancerecord(vehicle_id, provider_name, policy_number, start_date, end_date, insurance_status)
select vehicle_id, 'Maseru Mutual', 'POL-D4890-2026', date '2026-03-01', date '2027-03-01', 'Active'
from vehicle where registration_number = 'D 4890 LS'
on conflict (policy_number) do update set insurance_status = excluded.insurance_status, end_date = excluded.end_date;

-- Workshop service history.
insert into servicerecord(vehicle_id, service_date, service_type, description, cost)
select vehicle_id, date '2026-02-14', 'Inspection', 'Annual safety inspection completed with brake adjustment.', 650.00
from vehicle where registration_number = 'A 1234 LS'
and not exists (select 1 from servicerecord s where s.vehicle_id = vehicle.vehicle_id and s.service_date = date '2026-02-14' and s.service_type = 'Inspection');

insert into servicerecord(vehicle_id, service_date, service_type, description, cost)
select vehicle_id, date '2026-03-05', 'Repair', 'Replaced front shocks and completed wheel alignment.', 2450.00
from vehicle where registration_number = 'B 2456 LS'
and not exists (select 1 from servicerecord s where s.vehicle_id = vehicle.vehicle_id and s.service_date = date '2026-03-05' and s.service_type = 'Repair');

insert into servicerecord(vehicle_id, service_date, service_type, description, cost)
select vehicle_id, date '2026-03-20', 'Oil Change', 'Oil and filter changed; vehicle cleared for daily use.', 480.00
from vehicle where registration_number = 'C 3678 LS'
and not exists (select 1 from servicerecord s where s.vehicle_id = vehicle.vehicle_id and s.service_date = date '2026-03-20' and s.service_type = 'Oil Change');

insert into servicerecord(vehicle_id, service_date, service_type, description, cost)
select vehicle_id, date '2026-04-08', 'Diagnostics', 'Engine warning diagnosed; oxygen sensor fault recorded.', 720.00
from vehicle where registration_number = 'D 4890 LS'
and not exists (select 1 from servicerecord s where s.vehicle_id = vehicle.vehicle_id and s.service_date = date '2026-04-08' and s.service_type = 'Diagnostics');

insert into servicerecord(vehicle_id, service_date, service_type, description, cost)
select vehicle_id, date '2026-04-18', 'Inspection', 'Pre-sale condition check completed for buyer verification.', 550.00
from vehicle where registration_number = 'E 5021 LS'
and not exists (select 1 from servicerecord s where s.vehicle_id = vehicle.vehicle_id and s.service_date = date '2026-04-18' and s.service_type = 'Inspection');

-- Customer queries answered by the workshop/customer support flow.
insert into customerquery(customer_id, vehicle_id, query_date, query_text, response_text, status)
select c.customer_id, v.vehicle_id, date '2026-04-12', 'Please confirm if my last inspection is recorded before I sell the car.', 'Inspection is recorded and visible to authorized users.', 'Answered'
from customer c join vehicle v on v.owner_id = c.customer_id
where c.email = 'thabo.mokoena@gmail.com' and v.registration_number = 'A 1234 LS'
and not exists (select 1 from customerquery q where q.customer_id = c.customer_id and q.vehicle_id = v.vehicle_id and q.query_text like 'Please confirm if my last inspection%');

insert into customerquery(customer_id, vehicle_id, query_date, query_text, response_text, status)
select c.customer_id, v.vehicle_id, date '2026-04-25', 'The engine light came back after the last trip. Can workshop check it?', null, 'Pending'
from customer c join vehicle v on v.owner_id = c.customer_id
where c.email = 'palesa.ramohloli@gmail.com' and v.registration_number = 'D 4890 LS'
and not exists (select 1 from customerquery q where q.customer_id = c.customer_id and q.vehicle_id = v.vehicle_id and q.query_text like 'The engine light came back%');

-- Police reports and violations.
insert into policereport(vehicle_id, report_date, report_type, description, officer_name)
select vehicle_id, date '2026-03-12', 'Accident', 'Minor rear-end accident reported near Pioneer Mall.', 'Khotso Mofokeng'
from vehicle where registration_number = 'B 2456 LS'
and not exists (select 1 from policereport p where p.vehicle_id = vehicle.vehicle_id and p.report_date = date '2026-03-12' and p.report_type = 'Accident');

insert into policereport(vehicle_id, report_date, report_type, description, officer_name)
select vehicle_id, date '2026-04-26', 'Theft', 'Owner reported vehicle missing from Roma overnight parking.', 'Lineo Khumalo'
from vehicle where registration_number = 'E 5021 LS'
and not exists (select 1 from policereport p where p.vehicle_id = vehicle.vehicle_id and p.report_date = date '2026-04-26' and p.report_type = 'Theft');

insert into violation(vehicle_id, violation_date, violation_type, fine_amount, status)
select vehicle_id, date '2026-02-28', 'Speeding', 450.00, 'Paid'
from vehicle where registration_number = 'A 1234 LS'
and not exists (select 1 from violation vi where vi.vehicle_id = vehicle.vehicle_id and vi.violation_date = date '2026-02-28' and vi.violation_type = 'Speeding');

insert into violation(vehicle_id, violation_date, violation_type, fine_amount, status)
select vehicle_id, date '2026-04-15', 'Expired insurance displayed during checkpoint', 900.00, 'Unpaid'
from vehicle where registration_number = 'C 3678 LS'
and not exists (select 1 from violation vi where vi.vehicle_id = vehicle.vehicle_id and vi.violation_date = date '2026-04-15' and vi.violation_type = 'Expired insurance displayed during checkpoint');

insert into violation(vehicle_id, violation_date, violation_type, fine_amount, status)
select vehicle_id, date '2026-04-21', 'Illegal parking', 250.00, 'Unpaid'
from vehicle where registration_number = 'D 4890 LS'
and not exists (select 1 from violation vi where vi.vehicle_id = vehicle.vehicle_id and vi.violation_date = date '2026-04-21' and vi.violation_type = 'Illegal parking');

-- Insurance problem reports. Theft claim is paired with the police case above.
insert into insuranceclaim(customer_id, vehicle_id, report_date, problem_type, description, status)
select c.customer_id, v.vehicle_id, date '2026-04-22', 'Mechanical', 'Customer reported engine warning and rough idle after long trip.', 'Under Review'
from customer c join vehicle v on v.owner_id = c.customer_id
where c.email = 'palesa.ramohloli@gmail.com' and v.registration_number = 'D 4890 LS'
and not exists (select 1 from insuranceclaim ic where ic.customer_id = c.customer_id and ic.vehicle_id = v.vehicle_id and ic.problem_type = 'Mechanical' and ic.report_date = date '2026-04-22');

insert into insuranceclaim(customer_id, vehicle_id, report_date, problem_type, description, status)
select c.customer_id, v.vehicle_id, date '2026-04-26', 'Theft', 'Customer reported vehicle stolen; police case opened automatically in system.', 'Submitted'
from customer c join vehicle v on v.owner_id = c.customer_id
where c.email = 'neo.ralebitso@yahoo.com' and v.registration_number = 'E 5021 LS'
and not exists (select 1 from insuranceclaim ic where ic.customer_id = c.customer_id and ic.vehicle_id = v.vehicle_id and ic.problem_type = 'Theft' and ic.report_date = date '2026-04-26');

commit;
