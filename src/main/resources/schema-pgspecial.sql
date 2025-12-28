create type status as enum ('Working', 'Vacation', 'Retired', 'Dead', 'Lost');

create table employees(
    id uuid not null primary key,
    firstname varchar(128) not null,
    lastname varchar(128) not null,
    address varchar(128) not null,
    status status not null,
    dob date not null,
    flags bit(128) not null
);

CREATE CAST (varchar AS status)
    WITH INOUT
    AS IMPLICIT;

CREATE CAST (varchar AS bits)
    WITH INOUT
    AS IMPLICIT;

CREATE CAST (varchar AS uuid)
    WITH INOUT
    AS IMPLICIT;

create index employees_firstname_idx on employees(firstname);
create index employees_lastname_idx on employees(lastname);
create index employees_dob_idx on employees(dob);
create index employees_status_idx on employees(status);

