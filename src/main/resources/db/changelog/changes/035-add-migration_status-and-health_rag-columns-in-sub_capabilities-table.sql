--liquibase formatted sql

--changeset PradeepMaiya:add_health_rag_column_to_sub_capabilities
--preconditions onFail:MARK_RAN, onError:MARK_RAN
--precondition-sql-check expectedResult:0 SELECT COUNT(*) FROM information_schema.columns WHERE table_schema = 'public' and table_name = 'sub_capabilities' and column_name in ('health_rag')
ALTER TABLE sub_capabilities ADD health_rag TEXT;

--rollback ALTER TABLE sub_capabilities DROP health_rag;

--changeset PradeepMaiya:add_migration_status_column_to_sub_capabilities
--preconditions onFail:MARK_RAN, onError:MARK_RAN
--precondition-sql-check expectedResult:0 SELECT COUNT(*) FROM information_schema.columns WHERE table_schema = 'public' and table_name = 'sub_capabilities' and column_name in ('migration_status')
ALTER TABLE sub_capabilities ADD migration_status TEXT;

--rollback ALTER TABLE sub_capabilities DROP migration_status;