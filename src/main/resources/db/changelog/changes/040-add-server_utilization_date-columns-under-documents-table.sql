--liquibase formatted sql

--changeset PradeepMaiya:add-server_utilization_start_date-column-under-documents
--preconditions onFail:MARK_RAN, onError:MARK_RAN
--precondition-sql-check expectedResult:0 SELECT COUNT(*) FROM information_schema.columns WHERE table_schema = 'public' and table_name = 'documents' and column_name in ('server_utilization_start_date')
ALTER TABLE documents ADD server_utilization_start_date DATE;

--rollback ALTER TABLE documents DROP server_utilization_start_date;

--changeset PradeepMaiya:add-server_utilization_end_date-column-under-documents
--preconditions onFail:MARK_RAN, onError:MARK_RAN
--precondition-sql-check expectedResult:0 SELECT COUNT(*) FROM information_schema.columns WHERE table_schema = 'public' and table_name = 'documents' and column_name in ('server_utilization_end_date')
ALTER TABLE documents ADD server_utilization_end_date DATE;

--rollback ALTER TABLE documents DROP server_utilization_end_date;