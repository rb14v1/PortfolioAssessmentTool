--liquibase formatted sql

--changeset bolgerj:change_discovery_to_customer
--preconditions onFail:MARK_RAN, onError:MARK_RAN
--precondition-sql-check expectedResult:0 SELECT COUNT(*) FROM information_schema.tables WHERE table_schema = 'public' AND table_name ='customer_configs'
--comment: Renaming discovery to customer and removing unnecessary cols
alter table discovery_configs rename to customer_configs;
alter table customer_configs drop column editable;
drop table discovery_synonyms;
alter table discoveries rename to customers;
alter table customers drop column project_name;
alter table applications rename column discovery_id to customer_id;
alter table infrastructures rename column discovery_id to customer_id;
alter table components rename column discovery_id to customer_id;
alter table dependencies rename column discovery_id to customer_id;
alter table documents rename column discovery_id to customer_id;
alter table document_validation_messages rename column discovery_id to customer_id;
alter table customer_configs rename column discovery_id to customer_id;
alter table carbon_footprint rename column discovery_id to customer_id;
alter table data_centre rename column discovery_id to customer_id;