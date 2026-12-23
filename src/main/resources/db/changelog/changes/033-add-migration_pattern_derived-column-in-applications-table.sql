--liquibase formatted sql

--changeset PradeepMaiya:add_migration_pattern_derived_in_application
--preconditions onFail:MARK_RAN, onError:MARK_RAN
--precondition-sql-check expectedResult:0 SELECT COUNT(*) FROM information_schema.columns WHERE table_schema = 'public' and table_name = 'applications' and column_name in ('migration_pattern_derived')
ALTER TABLE applications ADD migration_pattern_derived TEXT;

--rollback ALTER TABLE applications DROP migration_pattern_derived;