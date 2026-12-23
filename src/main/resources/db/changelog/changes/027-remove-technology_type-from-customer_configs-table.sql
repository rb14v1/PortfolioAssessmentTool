--liquibase formatted sql

--changeset PradeepM:remove-technology_type-from-customer_configs-table
--preconditions onFail:MARK_RAN, onError:MARK_RAN
--precondition-sql-check expectedResult:1 SELECT COUNT(*) FROM information_schema.tables WHERE table_schema = 'public' AND table_name ='customer_configs'
delete from customer_configs where type='technology_type'

--rollback INSERT INTO discovery_configs ( "type","code","min","max","label","rating","description","sort_order","editable" ) VALUES ('technology_type','.net_classic',null,null,'.Net Framework',null,'.Net Framework Application',null,'NONE'),('technology_type','.net',null,null,'.Net Core/6',null,'.Net Core/6 Application',null,'NONE'),('technology_type','java',null,null,'Java',null,'Java Application',null,'NONE'),('technology_type','python',null,null,'Python',null,'Python Application',null,'NONE'),('technology_type','proprietary',null,null,'Proprietry',null,'Other Proprietry Technology',null,'NONE'),('technology_type','php',null,null,'PHP',null,'PHP Application',null,'NONE'),('technology_type','wordpress',null,null,'Wordpress',null,'Wordpress Application',null,'NONE');