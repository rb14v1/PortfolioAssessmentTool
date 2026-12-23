--liquibase formatted sql

--changeset pillaia:alter_app_data_complete_derived
--preconditions onFail:MARK_RAN, onError:MARK_RAN
--precondition-sql-check expectedResult:1 SELECT COUNT(*) FROM information_schema.columns WHERE table_schema = 'public' AND table_name ='applications' and column_name in ('data_complete_derived')
ALTER TABLE applications ALTER COLUMN data_complete_derived DROP DEFAULT;
ALTER TABLE applications ALTER column data_complete_derived TYPE INTEGER USING (CASE WHEN data_complete_derived THEN 100 ELSE 0 END);
--rollback ALTER TABLE applications ALTER COLUMN data_complete_derived TYPE BOOLEAN USING (data_complete_derived::boolean);
--rollback ALTER TABLE applications ALTER COLUMN data_complete_derived SET DEFAULT false;

--changeset pillaia:alter_infra_data_complete_derived
--preconditions onFail:MARK_RAN, onError:MARK_RAN
--precondition-sql-check expectedResult:1 SELECT COUNT(*) FROM information_schema.columns WHERE table_schema = 'public' AND table_name ='infrastructures' and column_name in ('data_complete_derived')
ALTER TABLE infrastructures ALTER COLUMN data_complete_derived DROP DEFAULT;
ALTER TABLE infrastructures ALTER column data_complete_derived TYPE INTEGER USING (CASE WHEN data_complete_derived THEN 100 ELSE 0 END);
--rollback ALTER TABLE infrastructures ALTER COLUMN data_complete_derived TYPE BOOLEAN USING (data_complete_derived::boolean);
--rollback ALTER TABLE infrastructures ALTER COLUMN data_complete_derived SET DEFAULT false;

--changeset pillaia:alter_comp_data_complete_derived
--preconditions onFail:MARK_RAN, onError:MARK_RAN
--precondition-sql-check expectedResult:1 SELECT COUNT(*) FROM information_schema.columns WHERE table_schema = 'public' AND table_name ='components' and column_name in ('data_complete_derived')
ALTER TABLE components ALTER COLUMN data_complete_derived DROP DEFAULT;
ALTER TABLE components ALTER column data_complete_derived TYPE INTEGER USING (CASE WHEN data_complete_derived THEN 100 ELSE 0 END);
--rollback ALTER TABLE components ALTER COLUMN data_complete_derived TYPE BOOLEAN USING (data_complete_derived::boolean);
--rollback ALTER TABLE components ALTER COLUMN data_complete_derived SET DEFAULT false;

--changeset pillaia:alter_dep_data_complete_derived
--preconditions onFail:MARK_RAN, onError:MARK_RAN
--precondition-sql-check expectedResult:1 SELECT COUNT(*) FROM information_schema.columns WHERE table_schema = 'public' AND table_name ='dependencies' and column_name in ('data_complete_derived')
ALTER TABLE dependencies ALTER COLUMN data_complete_derived DROP DEFAULT;
ALTER TABLE dependencies ALTER column data_complete_derived TYPE INTEGER USING (CASE WHEN data_complete_derived THEN 100 ELSE 0 END);
--rollback ALTER TABLE dependencies ALTER COLUMN data_complete_derived TYPE BOOLEAN USING (data_complete_derived::boolean);
--rollback ALTER TABLE dependencies ALTER COLUMN data_complete_derived SET DEFAULT false;


