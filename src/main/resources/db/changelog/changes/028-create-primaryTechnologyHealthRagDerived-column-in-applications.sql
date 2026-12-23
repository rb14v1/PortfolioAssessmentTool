--liquibase formatted sql

--changeset PradeepMaiya:add_primary_technology_health_rag_derived
--preconditions onFail:MARK_RAN, onError:MARK_RAN
--precondition-sql-check expectedResult:0 SELECT COUNT(*) FROM information_schema.columns WHERE table_schema = 'public' and table_name = 'applications' and column_name in ('primary_technology_health_rag_derived')
ALTER TABLE applications ADD primary_technology_health_rag_derived TEXT;

--rollback ALTER TABLE applications DROP primary_technology_health_rag_derived;

--changeset PradeepM:drop_primary_technology_end_of_support_date_in_application
--preconditions onFail:MARK_RAN, onError:MARK_RAN
--precondition-sql-check expectedResult:1 SELECT COUNT(*) FROM information_schema.columns WHERE table_schema = 'public' AND table_name ='applications' and column_name in ('primary_technology_end_of_support_date')
alter table applications drop column primary_technology_end_of_support_date;

--rollback  alter table applications ADD primary_technology_end_of_support_date TIMESTAMP WITHOUT TIME ZONE;

--changeset PradeepM:drop_primary_technology_support_status_in_application
--preconditions onFail:MARK_RAN, onError:MARK_RAN
--precondition-sql-check expectedResult:1 SELECT COUNT(*) FROM information_schema.columns WHERE table_schema = 'public' AND table_name ='applications' and column_name in ('primary_technology_support_status')
alter table applications drop column primary_technology_support_status;

--rollback  alter table applications ADD primary_technology_support_status TEXT;