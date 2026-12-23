--liquibase formatted sql

--changeset bolgerj:change_clustered_datatype
--preconditions onFail:MARK_RAN, onError:MARK_RAN
--precondition-sql-check expectedResult:0 SELECT count(*) FROM information_schema.columns where table_schema = 'public'AND table_name ='components'and column_name = 'clustered' and data_type = 'boolean'
update components set clustered = 'true' where clustered = 'Yes';
update components set clustered = 'false' where clustered = 'No';
update components set clustered = null where clustered not in ('true', 'false');
alter TABLE components alter column clustered TYPE bool using (clustered::bool);

--changeset bolgerj:additional_config_entries
--preconditions onFail:MARK_RAN, onError:MARK_RAN
--precondition-sql-check expectedResult:1 SELECT count(*) FROM discovery_configs where discovery_id is null and type='infrastructure_type' and code='server'
update discovery_configs set code='app_server', label='Application Server', description='Application Server' where type='infrastructure_type' and code='server';
INSERT INTO discovery_configs ( "type","code","label","description","editable" )
VALUES
('support_status','market_driven','Market Driven Support','Application Technology is in Market Driven Support','NONE'),
('technology_type','c++','C++','C++','NONE'),
('technology_type','java','Java','Java','NONE'),
('technology_type','oracle_as','Oracle Application Server','Oracle Application Server','NONE'),
('technology_type','oracle_ebs','Oracle E-Business Suite','Oracle E-Business Suite','NONE'),
('environment','test','Test','Test','NONE'),
('environment','qa','QA','QA','NONE'),
('environment','qa_dr','QA_DR','QA_DR','NONE'),
('environment','stress','STRESS','STRESS','NONE'),
('application_category','bespoke','Bespoke','Bespoke','NONE'),
('application_category','product','Product','Product','NONE'),
('application_category','sap','SAP','SAP','NONE'),
('application_category','ot','OT','OT','NONE'),
('application_category','db','Database','Database','NONE'),
('application_category','middleware','Middleware','Middleware','NONE'),
('application_category','process','Process','Process','NONE'),
('infrastructure_type','db_server','Database Server','Database Server','NONE');
