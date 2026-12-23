--liquibase formatted sql

--changeset PradeepM:remove_cloud_readiness_derived_in_application
--preconditions onFail:MARK_RAN, onError:MARK_RAN
--precondition-sql-check expectedResult:2 SELECT COUNT(*) FROM information_schema.columns WHERE table_schema = 'public' AND table_name ='applications' and column_name in ('cloud_readiness_derived','health_rag')
alter table applications rename column health_rag to health_rag_derived;
alter table applications drop column cloud_readiness_derived;

--rollback  alter table applications add cloud_readiness_derived text;
--rollback  alter table applications rename column health_rag_derived to health_rag;

--changeset PradeepM:remove_cloud_readiness_derived_in_infrastructures
--preconditions onFail:MARK_RAN, onError:MARK_RAN
--precondition-sql-check expectedResult:2 SELECT COUNT(*) FROM information_schema.columns WHERE table_schema = 'public' AND table_name ='infrastructures' and column_name in ('cloud_readiness_derived','health_rag')
alter table infrastructures rename column health_rag to health_rag_derived;
alter table infrastructures drop column cloud_readiness_derived;

--rollback  alter table infrastructures add cloud_readiness_derived text;
--rollback  alter table infrastructures rename column health_rag_derived to health_rag;

--changeset PradeepM:remove_cloud_readiness_derived_in_components
--preconditions onFail:MARK_RAN, onError:MARK_RAN
--precondition-sql-check expectedResult:2 SELECT COUNT(*) FROM information_schema.columns WHERE table_schema = 'public' AND table_name ='components' and column_name in ('cloud_readiness_derived','health_rag')
alter table components rename column health_rag to health_rag_derived;
alter table components drop column cloud_readiness_derived;

--rollback  alter table components add cloud_readiness_derived text;
--rollback  alter table components rename column health_rag_derived to health_rag;