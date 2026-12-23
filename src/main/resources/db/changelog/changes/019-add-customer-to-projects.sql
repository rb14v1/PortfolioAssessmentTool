--liquibase formatted sql

--changeset SuchiraS:add_customer_id_column_to_projects
--preconditions onFail:MARK_RAN, onError:MARK_RAN
--precondition-sql-check expectedResult:0 SELECT COUNT(*) FROM information_schema.columns WHERE table_schema = 'public' and table_name = 'projects' and column_name in ('customer_id')
alter table public.projects ADD customer_id BIGINT;
alter table public.projects ADD CONSTRAINT "projects_customer_id_link" FOREIGN KEY ("customer_id") REFERENCES "customers" ("id") ON UPDATE NO ACTION ON DELETE NO ACTION;
--rollback alter table public.projects drop column customer_id;