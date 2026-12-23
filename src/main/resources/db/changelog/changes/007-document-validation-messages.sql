--liquibase formatted sql

--changeset bolgerj:validation_messages
--preconditions onFail:MARK_RAN, onError:MARK_RAN
--precondition-sql-check expectedResult:0 SELECT count(*) FROM information_schema.tables where table_schema = 'public' AND table_name = 'document_validation_messages'
--comment: Rename of validation_errors table and addition of columns to support inclusion of auto correction messages
alter table validation_errors rename to document_validation_messages;
alter table document_validation_messages add column new_value text, add column type text;