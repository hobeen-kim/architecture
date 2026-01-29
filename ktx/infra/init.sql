-- Seed train/car data used by the reservation API.
-- (Schema for seats/reservations is created by the API at startup/migrations.)

create table if not exists train (
  train_id bigserial primary key,
  name varchar(100) not null
);

create unique index if not exists ux_train_name on train(name);

create table if not exists car (
  car_id bigserial primary key,
  train_id bigint not null references train(train_id),
  car_number int not null
);

create unique index if not exists ux_car_train_number on car(train_id, car_number);

insert into train(name)
values ('KTX-001')
on conflict do nothing;

-- One train with 3 cars by default.
insert into car(train_id, car_number)
select t.train_id, n
from train t
cross join (values (1), (2), (3)) as v(n)
where t.name = 'KTX-001'
on conflict do nothing;
