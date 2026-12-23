--liquibase formatted sql

--changeset PradeepMaiya:add_system_recommended_mapping_in_documents
--preconditions onFail:MARK_RAN, onError:MARK_RAN
--precondition-sql-check expectedResult:0 SELECT COUNT(*) FROM information_schema.columns WHERE table_schema = 'public' and table_name = 'documents' and column_name in ('system_recommended_mapping')
ALTER TABLE documents ADD system_recommended_mapping TEXT;

--rollback ALTER TABLE documents DROP system_recommended_mapping;