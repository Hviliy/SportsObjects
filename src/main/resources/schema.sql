DROP TABLE IF EXISTS sports_object;

CREATE TABLE sports_object (
                               id int not null primary key,
                               name varchar(1000),
                               region varchar(500),
                               full_address varchar(2000),
                               registry_date date
);