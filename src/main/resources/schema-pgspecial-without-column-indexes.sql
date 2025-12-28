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


