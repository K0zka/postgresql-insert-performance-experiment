create table employees(
    id varchar(128) not null primary key,
    firstname varchar(128) not null,
    lastname varchar(128) not null,
    address varchar(128) not null,
    status varchar(16) not null,
    dob date not null,
    flags char(128) not null
);

create index employees_id_pidx on employees

