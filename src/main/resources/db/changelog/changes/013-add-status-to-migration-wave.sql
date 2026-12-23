--liquibase formatted sql

--changeset pillaia:add_status_column_to_migration_record
--preconditions onFail:MARK_RAN, onError:MARK_RAN
--precondition-sql-check expectedResult:0 SELECT COUNT(*) FROM information_schema.columns WHERE table_schema = 'public' and table_name = 'migration_records' and column_name in ('status')
alter table public.migration_records ADD status TEXT;