--liquibase formatted sql

--changeset PradeepM:alter_component_application_table
--preconditions onFail:MARK_RAN, onError:MARK_RAN
--precondition-sql-check expectedResult:0 SELECT COUNT(*) FROM information_schema.columns WHERE table_schema = 'public' AND table_name ='component_application' and column_name = 'description' and data_type = 'text'
alter TABLE component_application ADD description text;
