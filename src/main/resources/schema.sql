create table employees(
    id varchar(128) not null primary key,
    firstname varchar(128) not null,
    lastname varchar(128) not null,
    address varchar(128) not null,
    status varchar(16) not null,
    dob date not null,
    flags char(128) not null
);

create index employees_firstname_idx on employees(firstname);
create index employees_lastname_idx on employees(lastname);
create index employees_dob_idx on employees(dob);
create index employees_status_idx on employees(status);

