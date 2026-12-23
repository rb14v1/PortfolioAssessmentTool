--liquibase formatted sql

--changeset PradeepMaiya:select-list-of-primary-technology-details-from-applications
--preconditions onFail:MARK_RAN, onError:MARK_RAN
--precondition-sql-check expectedResult:3 SELECT COUNT(*) FROM information_schema.columns WHERE table_schema = 'public' and table_name = 'applications' and column_name in ('primary_technology', 'primary_technology_version', 'primary_technology_health_rag_derived');
INSERT INTO technologies (name, version, health_rag_derived, application_id)
SELECT primary_technology, primary_technology_version, primary_technology_health_rag_derived, id
FROM applications
WHERE primary_technology IS NOT NULL AND primary_technology_version IS NOT NULL;

--rollback UPDATE applications AS a SET primary_technology = t.name, primary_technology_version = t.version, primary_technology_health_rag_derived = t.health_rag_derived FROM technologies AS t WHERE t.application_id = a.id AND t.name IS NOT NULL AND t.version IS NOT NULL;
--rollback DELETE FROM technologies WHERE application_id IN (SELECT id FROM applications WHERE primary_technology IS NOT NULL);

--changeset PradeepMaiya:remove-primary-technology-related-columns-under-applications
--preconditions onFail:MARK_RAN, onError:MARK_RAN
--precondition-sql-check expectedResult:3 SELECT COUNT(*) FROM information_schema.columns WHERE table_schema = 'public' and table_name = 'applications' and column_name in ('primary_technology', 'primary_technology_version', 'primary_technology_health_rag_derived');
ALTER TABLE applications DROP COLUMN primary_technology, DROP COLUMN primary_technology_version, DROP COLUMN primary_technology_health_rag_derived;

--rollback ALTER TABLE applications ADD primary_technology text, ADD primary_technology_version text, ADD primary_technology_health_rag_derived text;