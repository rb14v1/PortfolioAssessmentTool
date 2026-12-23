--liquibase formatted sql

--changeset bolgerj:os_rules
--comment: Remove obsolete operating_system config entries
delete from discovery_configs where type in ('operating_system', 'cloud_readiness_rating', 'cloud_readiness_rag');