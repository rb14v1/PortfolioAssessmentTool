--liquibase formatted sql

--changeset pillaia:update-sla-config-codes
update customer_configs set code = 'Platinum' where type ='availability_sla' and code='Tier 0';
update customer_configs set code = 'Gold' where type ='availability_sla' and code='Tier 1';
update customer_configs set code = 'Silver' where type ='availability_sla' and code='Tier 2';
update customer_configs set code = 'Bronze' where type ='availability_sla' and code='Tier 3';

--rollback update customer_configs set code = 'Tier 0' where type ='availability_sla' and code='Platinum;
--rollback update customer_configs set code = 'Tier 1' where type ='availability_sla' and code='Gold';
--rollback update customer_configs set code = 'Tier 2' where type ='availability_sla' and code='Silver';
--rollback update customer_configs set code = 'Tier 3' where type ='availability_sla' and code='Bronze';