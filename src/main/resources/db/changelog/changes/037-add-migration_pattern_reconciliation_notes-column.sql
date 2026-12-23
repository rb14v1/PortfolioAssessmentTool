--liquibase formatted sql

--changeset PradeepMaiya:add_migration_pattern_reconciliation_notes_column_to_applications
--preconditions onFail:MARK_RAN, onError:MARK_RAN
--precondition-sql-check expectedResult:0 SELECT COUNT(*) FROM information_schema.columns WHERE table_schema = 'public' and table_name = 'applications' and column_name in ('migration_pattern_reconciliation_notes')
ALTER TABLE applications ADD migration_pattern_reconciliation_notes TEXT;

--rollback ALTER TABLE applications DROP migration_pattern_reconciliation_notes;

--changeset PradeepMaiya:add_migration_pattern_reconciliation_notes_column_to_infrastructures
--preconditions onFail:MARK_RAN, onError:MARK_RAN
--precondition-sql-check expectedResult:0 SELECT COUNT(*) FROM information_schema.columns WHERE table_schema = 'public' and table_name = 'infrastructures' and column_name in ('migration_pattern_reconciliation_notes')
ALTER TABLE infrastructures ADD migration_pattern_reconciliation_notes TEXT;

--rollback ALTER TABLE infrastructures DROP migration_pattern_reconciliation_notes;

--changeset PradeepMaiya:add_migration_pattern_reconciliation_notes_column_to_components
--preconditions onFail:MARK_RAN, onError:MARK_RAN
--precondition-sql-check expectedResult:0 SELECT COUNT(*) FROM information_schema.columns WHERE table_schema = 'public' and table_name = 'components' and column_name in ('migration_pattern_reconciliation_notes')
ALTER TABLE components ADD migration_pattern_reconciliation_notes TEXT;

--rollback ALTER TABLE components DROP migration_pattern_reconciliation_notes;