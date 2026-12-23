--liquibase formatted sql

--changeset PradeepM:alter_data_complete_derived_applications
--preconditions onFail:MARK_RAN, onError:MARK_RAN
--precondition-sql-check expectedResult:1 SELECT COUNT(*) FROM information_schema.columns WHERE table_schema = 'public' AND table_name ='applications' and column_name in ('data_complete_derived')
ALTER TABLE applications RENAME COLUMN data_complete_derived to data_completeness_derived;

--rollback ALTER TABLE applications RENAME COLUMN data_completeness_derived to data_complete_derived;

--changeset PradeepM:alter_data_complete_derived_infrastructures
--preconditions onFail:MARK_RAN, onError:MARK_RAN
--precondition-sql-check expectedResult:1 SELECT COUNT(*) FROM information_schema.columns WHERE table_schema = 'public' AND table_name ='infrastructures' and column_name in ('data_complete_derived')
ALTER TABLE infrastructures RENAME COLUMN data_complete_derived to data_completeness_derived;

--rollback ALTER TABLE infrastructures RENAME COLUMN data_completeness_derived to data_complete_derived;

--changeset PradeepM:alter_data_complete_derived_components
--preconditions onFail:MARK_RAN, onError:MARK_RAN
--precondition-sql-check expectedResult:1 SELECT COUNT(*) FROM information_schema.columns WHERE table_schema = 'public' AND table_name ='components' and column_name in ('data_complete_derived')
ALTER TABLE components RENAME COLUMN data_complete_derived to data_completeness_derived;

--rollback ALTER TABLE components RENAME COLUMN data_completeness_derived to data_complete_derived;

--changeset PradeepM:alter_data_complete_derived_dependencies
--preconditions onFail:MARK_RAN, onError:MARK_RAN
--precondition-sql-check expectedResult:1 SELECT COUNT(*) FROM information_schema.columns WHERE table_schema = 'public' AND table_name ='dependencies' and column_name in ('data_complete_derived')
ALTER TABLE dependencies RENAME COLUMN data_complete_derived to data_completeness_derived;

--rollback ALTER TABLE dependencies RENAME COLUMN data_completeness_derived to data_complete_derived;

--changeset PradeepM:add_in_scope_components
--preconditions onFail:MARK_RAN, onError:MARK_RAN
--precondition-sql-check expectedResult:0 SELECT COUNT(*) FROM information_schema.columns WHERE table_schema = 'public' AND table_name ='components' and column_name in ('in_scope')
ALTER TABLE components ADD COLUMN in_scope BOOLEAN DEFAULT TRUE;

--rollback ALTER TABLE components DROP COLUMN in_scope;

--changeset PradeepM:add_in_scope_dependencies
--preconditions onFail:MARK_RAN, onError:MARK_RAN
--precondition-sql-check expectedResult:0 SELECT COUNT(*) FROM information_schema.columns WHERE table_schema = 'public' AND table_name ='dependencies' and column_name in ('in_scope')
ALTER TABLE dependencies ADD COLUMN in_scope BOOLEAN DEFAULT TRUE;

--rollback ALTER TABLE dependencies DROP COLUMN in_scope;

