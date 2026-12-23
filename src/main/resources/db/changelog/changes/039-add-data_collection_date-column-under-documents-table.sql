--liquibase formatted sql

--changeset PradeepMaiya:add-data_collection_date-column-under-documents
--preconditions onFail:MARK_RAN, onError:MARK_RAN
--precondition-sql-check expectedResult:0 SELECT COUNT(*) FROM information_schema.columns WHERE table_schema = 'public' and table_name = 'documents' and column_name in ('data_collection_date')
ALTER TABLE documents ADD data_collection_date DATE;

--rollback ALTER TABLE documents DROP data_collection_date;
