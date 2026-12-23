--liquibase formatted sql

--changeset bolgerj:add_customer_users_table
--preconditions onFail:MARK_RAN, onError:MARK_RAN
--precondition-sql-check expectedResult:0 SELECT COUNT(*) FROM information_schema.tables WHERE table_schema = 'public' AND table_name ='customer_users'
CREATE TABLE customer_users (
   customer_id BIGINT NOT NULL,
   user_email TEXT NOT NULL,
   primary key (customer_id, user_email),
   CONSTRAINT customer_fk foreign key (customer_id) references customers(id)
);
--rollback drop table customer_users;
