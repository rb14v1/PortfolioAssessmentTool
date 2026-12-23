--liquibase formatted sql

--changeset PradeepMaiya:add-record_ref-column-in-document_validation_messages
--preconditions onFail:MARK_RAN, onError:MARK_RAN
--precondition-sql-check expectedResult:0 SELECT COUNT(*) FROM information_schema.columns WHERE table_schema = 'public' and table_name = 'document_validation_messages' and column_name in ('record_ref')
alter table document_validation_messages add record_ref text;

--rollback ALTER TABLE document_validation_messages DROP record_ref;
