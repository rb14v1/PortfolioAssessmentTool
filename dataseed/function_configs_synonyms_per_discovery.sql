DROP FUNCTION configs_synonyms_per_discovery;

CREATE OR REPLACE FUNCTION configs_synonyms_per_discovery (discoveryId bigint)
    RETURNS TABLE ("type" text, "code" text, "label" text, "discoveryId" bigint)
AS
$body$

SELECT "type", "code", "label", "discovery_id"
FROM discovery_configs
WHERE discovery_id = $1
UNION
SELECT "type", "code", "synonym", "discovery_id"
FROM discovery_synonyms
WHERE discovery_id = $1

ORDER BY "type", "code"

$body$
LANGUAGE sql;