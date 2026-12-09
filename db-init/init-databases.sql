-- Runs automatically once, the first time the postgres container initializes
-- its data volume (official postgres image behavior for anything placed in
-- /docker-entrypoint-initdb.d/). Creates one database per owning service, per
-- the team's "database per service, one shared Postgres container" decision.
CREATE DATABASE auth_db;
CREATE DATABASE catalogue_db;
CREATE DATABASE order_db;
CREATE DATABASE payment_db;
