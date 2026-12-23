--liquibase formatted sql

--changeset PradeepM:add_planning_status_column_in_migrations_table
--preconditions onFail:MARK_RAN, onError:MARK_RAN
--precondition-sql-check expectedResult:0 SELECT COUNT(*) FROM information_schema.columns WHERE table_schema = 'public' AND table_name ='migrations' and column_name in ('planning_status')
alter table migrations add planning_status TEXT;

--rollback alter table migrations drop column planning_status;