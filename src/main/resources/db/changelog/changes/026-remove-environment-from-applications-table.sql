--liquibase formatted sql

--changeset PradeepM:remove_environment_in_application
--preconditions onFail:MARK_RAN, onError:MARK_RAN
--precondition-sql-check expectedResult:1 SELECT COUNT(*) FROM information_schema.columns WHERE table_schema = 'public' AND table_name ='applications' and column_name in ('environment')
alter table applications drop column environment;

--rollback  alter table applications add environment text;
