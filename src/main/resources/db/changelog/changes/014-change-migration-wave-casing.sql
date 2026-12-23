--liquibase formatted sql

--changeset pillaia:change_migration_wave_predicted_startdate_casing
--preconditions onFail:MARK_RAN, onError:MARK_RAN
--precondition-sql-check expectedResult:1 SELECT COUNT(*) FROM information_schema.columns WHERE table_schema = 'public' and table_name = 'migration_waves' and column_name in ('predicatedStartDate')
--precondition-sql-check expectedResult:0 SELECT COUNT(*) FROM information_schema.columns WHERE table_schema = 'public' and table_name = 'migration_waves' and column_name in ('predicted_start_date')
--comment: Correcting the field names to follow snake case
alter table migration_waves rename column "predicatedStartDate" to predicted_start_date;

--changeset pillaia:change_migration_wave_predicted_enddate_casing
--preconditions onFail:MARK_RAN, onError:MARK_RAN
--precondition-sql-check expectedResult:1 SELECT COUNT(*) FROM information_schema.columns WHERE table_schema = 'public' and table_name = 'migration_waves' and column_name in ('predicatedEndDate')
--precondition-sql-check expectedResult:0 SELECT COUNT(*) FROM information_schema.columns WHERE table_schema = 'public' and table_name = 'migration_waves' and column_name in ('predicted_end_date')
--comment: Correcting the field names to follow snake case
alter table migration_waves rename column "predicatedEndDate" to predicted_end_date;

--changeset pillaia:change_migration_wave_actual_startdate_casing
--preconditions onFail:MARK_RAN, onError:MARK_RAN
--precondition-sql-check expectedResult:1 SELECT COUNT(*) FROM information_schema.columns WHERE table_schema = 'public' and table_name = 'migration_waves' and column_name in ('actualStartDate')
--precondition-sql-check expectedResult:0 SELECT COUNT(*) FROM information_schema.columns WHERE table_schema = 'public' and table_name = 'migration_waves' and column_name in ('actual_start_date')
--comment: Correcting the field names to follow snake case
alter table migration_waves rename column "actualStartDate" to actual_start_date;

--changeset pillaia:change_migration_wave_actual_enddate_casing
--preconditions onFail:MARK_RAN, onError:MARK_RAN
--precondition-sql-check expectedResult:1 SELECT COUNT(*) FROM information_schema.columns WHERE table_schema = 'public' and table_name = 'migration_waves' and column_name in ('actualEndDate')
--precondition-sql-check expectedResult:0 SELECT COUNT(*) FROM information_schema.columns WHERE table_schema = 'public' and table_name = 'migration_waves' and column_name in ('actual_end_date')
--comment: Correcting the field names to follow snake case
alter table migration_waves rename column "actualEndDate" to actual_end_date;