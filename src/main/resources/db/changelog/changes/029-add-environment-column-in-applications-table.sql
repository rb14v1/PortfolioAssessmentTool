--liquibase formatted sql

--changeset PradeepM:add_environment_column_in_applications_table
--preconditions onFail:MARK_RAN, onError:MARK_RAN
--precondition-sql-check expectedResult:0 SELECT COUNT(*) FROM information_schema.columns WHERE table_schema = 'public' AND table_name ='applications' and column_name in ('environment')
alter table applications add environment text;

--rollback alter table applications drop column environment;