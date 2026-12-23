--liquibase formatted sql

--changeset PradeepM:rename_cloud_readiness_in_application
--preconditions onFail:MARK_RAN, onError:MARK_RAN
--precondition-sql-check expectedResult:1 SELECT COUNT(*) FROM information_schema.columns WHERE table_schema = 'public' AND table_name ='applications' and column_name in ('cloud_readiness')
alter table applications rename column cloud_readiness to health_rag;

--rollback  alter table applications rename column health_rag to cloud_readiness;

--changeset PradeepM:add_health_rag_in_infrastructure
--preconditions onFail:MARK_RAN, onError:MARK_RAN
--precondition-sql-check expectedResult:0 SELECT COUNT(*) FROM information_schema.columns WHERE table_schema = 'public' AND table_name ='infrastructures' and column_name in ('health_rag')
alter table infrastructures rename column cloud_readiness to health_rag;
alter table infrastructures add cloud_readiness text;

--rollback  alter table infrastructures drop column cloud_readiness;
--rollback  alter table infrastructures rename column health_rag to cloud_readiness;

--changeset PradeepM:rename_cloud_readiness_in_component
--preconditions onFail:MARK_RAN, onError:MARK_RAN
--precondition-sql-check expectedResult:1 SELECT COUNT(*) FROM information_schema.columns WHERE table_schema = 'public' AND table_name ='components' and column_name in ('cloud_readiness')
alter table components rename column cloud_readiness to health_rag;

--rollback  alter table components rename column health_rag to cloud_readiness;

--changeset PradeepM:update_configs_for_cloud_readiness
--preconditions onFail:MARK_RAN, onError:MARK_RAN
--precondition-sql-check expectedResult:1 SELECT COUNT(*) FROM information_schema.tables WHERE table_schema = 'public' AND table_name ='customer_configs'
update customer_configs set type='health_rag' where type='cloud_readiness';

INSERT INTO customer_configs
( "type","code","min","max","label","rating","description","sort_order")
VALUES
('cloud_readiness','not ready',null,null,'Not Ready',30,'Not Ready',null),
('cloud_readiness','unknown readiness',null,null,'Unknown Readiness',20,'Unknown Readiness',null),
('cloud_readiness','ready with conditions',null,null,'Ready With Conditions',10,'Ready With Conditions',null),
('cloud_readiness','ready',null,null,'Ready',0,'Ready',null);

--rollback delete from customer_configs where type='cloud_readiness';
--rollback update customer_configs set type='cloud_readiness' where type='health_rag';