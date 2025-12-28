create table employees(
    id uuid not null primary key,
    firstname varchar(128) compression pglz not null,
    lastname varchar(128) compression pglz not null,
    address varchar(128) compression pglz not null,
    status status not null,
    dob date not null,
    flags bit(128) compression pglz not null
);