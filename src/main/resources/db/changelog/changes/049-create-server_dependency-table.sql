--liquibase formatted sql

--changeset DylanSheridan:create-server_dependency-table
--preconditions onFail:MARK_RAN, onError:MARK_RAN
--precondition-sql-check expectedResult:0 SELECT COUNT(*) FROM information_schema.tables WHERE table_schema = 'public' AND table_name ='server_dependencies'
CREATE TABLE "server_dependencies" (
   "customer_id" BIGINT,
   "source_server_id" BIGINT,
   "source_ip" TEXT,
   "source_app" TEXT,
   "source_process" TEXT,
   "destination_server_id" BIGINT,
   "destination_ip" TEXT,
   "destination_app" TEXT,
   "destination_port" BIGINT
);

ALTER TABLE "server_dependencies"
ADD CONSTRAINT "server_dependencies_foreign_key" FOREIGN KEY ("customer_id") REFERENCES "customers" ("id") ON UPDATE NO ACTION ON DELETE CASCADE;
ALTER TABLE "server_dependencies"
ADD CONSTRAINT "server_dependencies_foreign_key_source" FOREIGN KEY ("source_server_id") REFERENCES "infrastructures" ("id") ON UPDATE NO ACTION ON DELETE CASCADE;
ALTER TABLE "server_dependencies"
ADD CONSTRAINT "server_dependencies_foreign_key_destination" FOREIGN KEY ("destination_server_id") REFERENCES "infrastructures" ("id") ON UPDATE NO ACTION ON DELETE CASCADE;

--rollback drop table server_dependencies;
