--liquibase formatted sql

--changeset PradeepMaiya:add-carbon-emissions-column-under-customers
--preconditions onFail:MARK_RAN, onError:MARK_RAN
--precondition-sql-check expectedResult:0 SELECT COUNT(*) FROM information_schema.columns WHERE table_schema = 'public' and table_name = 'customers' and column_name in ('carbon_emissions')
alter table customers add carbon_emissions TEXT;

--rollback ALTER TABLE customers DROP carbon_emissions;
