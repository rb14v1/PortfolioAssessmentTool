--liquibase formatted sql

--changeset PradeepMaiya:add_migration_pattern_in_infrastructure
--preconditions onFail:MARK_RAN, onError:MARK_RAN
--precondition-sql-check expectedResult:0 SELECT COUNT(*) FROM information_schema.columns WHERE table_schema = 'public' and table_name = 'infrastructures' and column_name in ('migration_pattern')
ALTER TABLE infrastructures ADD migration_pattern TEXT;

--rollback ALTER TABLE infrastructures DROP migration_pattern;

--changeset PradeepMaiya:add_migration_pattern_derived_in_infrastructure
--preconditions onFail:MARK_RAN, onError:MARK_RAN
--precondition-sql-check expectedResult:0 SELECT COUNT(*) FROM information_schema.columns WHERE table_schema = 'public' and table_name = 'infrastructures' and column_name in ('migration_pattern_derived')
ALTER TABLE infrastructures ADD migration_pattern_derived TEXT;

--rollback ALTER TABLE infrastructures DROP migration_pattern_derived;