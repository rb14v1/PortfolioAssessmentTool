--liquibase formatted sql

--changeset bolgerj:add_app_doc_id
--preconditions onFail:MARK_RAN, onError:MARK_RAN
--precondition-sql-check expectedResult:0 SELECT COUNT(*) FROM information_schema.columns WHERE table_schema = 'public' AND table_name ='applications' and column_name in ('document_id')
alter table applications add column document_id bigint;
--rollback alter table applications drop column document_id;

--changeset bolgerj:add_infra_doc_id
--preconditions onFail:MARK_RAN, onError:MARK_RAN
--precondition-sql-check expectedResult:0 SELECT COUNT(*) FROM information_schema.columns WHERE table_schema = 'public' AND table_name ='infrastructures' and column_name in ('document_id')
alter table infrastructures add column document_id bigint;
--rollback alter table infrastructures drop column document_id;

--changeset bolgerj:add_comp_doc_id
--preconditions onFail:MARK_RAN, onError:MARK_RAN
--precondition-sql-check expectedResult:0 SELECT COUNT(*) FROM information_schema.columns WHERE table_schema = 'public' AND table_name ='components' and column_name in ('document_id')
alter table components add column document_id bigint;
--rollback alter table components drop column document_id;

--changeset bolgerj:add_dep_doc_id
--preconditions onFail:MARK_RAN, onError:MARK_RAN
--precondition-sql-check expectedResult:0 SELECT COUNT(*) FROM information_schema.columns WHERE table_schema = 'public' AND table_name ='dependencies' and column_name in ('document_id')
alter table dependencies add column document_id bigint;
--rollback alter table dependencies drop column document_id;

--changeset bolgerj:add_changelog_table
--preconditions onFail:MARK_RAN, onError:MARK_RAN
--precondition-sql-check expectedResult:0 SELECT COUNT(*) FROM information_schema.tables WHERE table_schema = 'public' AND table_name ='customer_changelogs'
CREATE TABLE customer_changelogs (
   entity_id BIGINT NOT NULL,
   entity_type TEXT NOT NULL,
   entity_reference TEXT NOT NULL,
   created_date TIMESTAMP WITHOUT TIME ZONE NOT NULL,
   created_by TEXT NOT NULL,
   customer_id BIGINT NOT NULL,
   document_id BIGINT,
   change_type TEXT,
   change_contents TEXT,
   CONSTRAINT customer_changelog_pk PRIMARY KEY (entity_id, entity_type, created_date)
);
CREATE INDEX doc_id_idx ON customer_changelogs (document_id);
CREATE INDEX cust_id_idx ON customer_changelogs (customer_id);
--rollback drop table customer_changelogs;
