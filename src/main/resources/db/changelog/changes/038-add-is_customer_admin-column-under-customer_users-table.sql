--liquibase formatted sql

--changeset PradeepMaiya:add_is_customer_admin_column_to_customer_users
--preconditions onFail:MARK_RAN, onError:MARK_RAN
--precondition-sql-check expectedResult:0 SELECT COUNT(*) FROM information_schema.columns WHERE table_schema = 'public' and table_name = 'customer_users' and column_name in ('is_customer_admin')
ALTER TABLE customer_users ADD is_customer_admin BOOLEAN;

--rollback ALTER TABLE customer_users DROP is_customer_admin;
