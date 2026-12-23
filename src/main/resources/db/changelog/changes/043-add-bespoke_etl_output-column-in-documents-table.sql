--liquibase formatted sql

--changeset PradeepMaiya:add_bespoke_etl_output_in_documents
--preconditions onFail:MARK_RAN, onError:MARK_RAN
--precondition-sql-check expectedResult:0 SELECT COUNT(*) FROM information_schema.columns WHERE table_schema = 'public' and table_name = 'documents' and column_name in ('bespoke_etl_output')
ALTER TABLE documents ADD bespoke_etl_output TEXT;

--rollback ALTER TABLE documents DROP bespoke_etl_output;

--changeset PradeepM:alter_system_recommended_mapping_in_documents
--preconditions onFail:MARK_RAN, onError:MARK_RAN
--precondition-sql-check expectedResult:1 SELECT COUNT(*) FROM information_schema.columns WHERE table_schema = 'public' AND table_name ='documents' and column_name in ('system_recommended_mapping')
ALTER TABLE documents RENAME COLUMN system_recommended_mapping to bespoke_mapping_output;

--rollback ALTER TABLE documents RENAME COLUMN bespoke_mapping_output to system_recommended_mapping;

--changeset PradeepM:alter_adf_error_message_in_documents
--preconditions onFail:MARK_RAN, onError:MARK_RAN
--precondition-sql-check expectedResult:1 SELECT COUNT(*) FROM information_schema.columns WHERE table_schema = 'public' AND table_name ='documents' and column_name in ('adf_error_message')
ALTER TABLE documents RENAME COLUMN adf_error_message to adf_output;

--rollback ALTER TABLE documents RENAME COLUMN adf_output to adf_error_message;

