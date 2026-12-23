--liquibase formatted sql

--changeset PradeepM:create_pat_features_table
--preconditions onFail:MARK_RAN, onError:MARK_RAN
--precondition-sql-check expectedResult:0 SELECT COUNT(*) FROM information_schema.tables WHERE table_schema = 'public' AND table_name ='pat_features'
CREATE TABLE "pat_features" (
   "name" TEXT NOT NULL,
   "is_enabled" BOOLEAN,
    CONSTRAINT "pat_features_pkey" PRIMARY KEY ("name")
);

--rollback drop table pat_features;

--changeset PradeepM:insert_records_for_pat_features_table
--preconditions onFail:MARK_RAN, onError:MARK_RAN
--precondition-sql-check expectedResult:0 SELECT count(*) FROM pat_features WHERE name='CUSTOMER_AUTH_CHECK'
INSERT INTO pat_features
( "name","is_enabled" )
VALUES
('CUSTOMER_AUTH_CHECK','true');

--rollback DELETE FROM pat_features WHERE name='CUSTOMER_AUTH_CHECK';