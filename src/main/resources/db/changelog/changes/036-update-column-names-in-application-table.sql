--liquibase formatted sql

--changeset PradeepM:rename_rto_derived_column
--preconditions onFail:MARK_RAN, onError:MARK_RAN
--precondition-sql-check expectedResult:1 SELECT COUNT(*) FROM information_schema.columns WHERE table_schema = 'public' AND table_name ='applications' and column_name in ('rto_derived')
ALTER TABLE applications RENAME COLUMN rto_derived to rto;

--rollback ALTER TABLE applications RENAME COLUMN rto to rto_derived;

--changeset PradeepM:rename_rpo_derived_column
--preconditions onFail:MARK_RAN, onError:MARK_RAN
--precondition-sql-check expectedResult:1 SELECT COUNT(*) FROM information_schema.columns WHERE table_schema = 'public' AND table_name ='applications' and column_name in ('rpo_derived')
ALTER TABLE applications RENAME COLUMN rpo_derived to rpo;

--rollback ALTER TABLE applications RENAME COLUMN rpo to rpo_derived;

--changeset PradeepM:rename_availability_sla_derived_column
--preconditions onFail:MARK_RAN, onError:MARK_RAN
--precondition-sql-check expectedResult:1 SELECT COUNT(*) FROM information_schema.columns WHERE table_schema = 'public' AND table_name ='applications' and column_name in ('availability_sla_derived')
ALTER TABLE applications RENAME COLUMN availability_sla_derived to availability_sla;

--rollback ALTER TABLE applications RENAME COLUMN availability_sla to availability_sla_derived;