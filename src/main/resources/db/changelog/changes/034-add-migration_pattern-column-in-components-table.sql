--liquibase formatted sql

--changeset PradeepMaiya:add_migration_pattern_in_component
--preconditions onFail:MARK_RAN, onError:MARK_RAN
--precondition-sql-check expectedResult:0 SELECT COUNT(*) FROM information_schema.columns WHERE table_schema = 'public' and table_name = 'components' and column_name in ('migration_pattern')
ALTER TABLE components ADD migration_pattern TEXT;

--rollback ALTER TABLE components DROP migration_pattern;

--changeset PradeepMaiya:add_migration_pattern_derived_in_component
--preconditions onFail:MARK_RAN, onError:MARK_RAN
--precondition-sql-check expectedResult:0 SELECT COUNT(*) FROM information_schema.columns WHERE table_schema = 'public' and table_name = 'components' and column_name in ('migration_pattern_derived')
ALTER TABLE components ADD migration_pattern_derived TEXT;

--rollback ALTER TABLE components DROP migration_pattern_derived;