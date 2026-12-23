--liquibase formatted sql

--changeset DylanSheridan:add-server_dependency_data_collection_start-to-customers-table
--preconditions onFail:MARK_RAN, onError:MARK_RAN
--precondition-sql-check expectedResult:0 SELECT COUNT(*) FROM information_schema.columns WHERE table_schema = 'public' and table_name = 'customers' and column_name in ('server_dependency_data_collection_start')
ALTER TABLE customers ADD server_dependency_data_collection_start DATE;

--rollback ALTER TABLE customers DROP server_dependency_data_collection_start;

--changeset DylanSheridan:add-server_dependency_data_collection_end-to-customers-table
--preconditions onFail:MARK_RAN, onError:MARK_RAN
--precondition-sql-check expectedResult:0 SELECT COUNT(*) FROM information_schema.columns WHERE table_schema = 'public' and table_name = 'customers' and column_name in ('server_dependency_data_collection_end_date')
ALTER TABLE customers ADD server_dependency_data_collection_end DATE;

--rollback ALTER TABLE customers DROP server_dependency_data_collection_end;