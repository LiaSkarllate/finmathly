-- The republishing routine of README 3.4.4. It clears the publication date
-- of the latest version of each security and of each index value, so that
-- the relay sends their snapshots to the queue again. A person runs it
-- against the registry database when the copy that the calculation service
-- holds is lost, or after a restore of the registry database:
--
--   psql --single-transaction --file republish_latest_versions.sql
--
-- An older version keeps its publication date, because the calculation
-- service holds only the latest version. A second run changes nothing more.

UPDATE security_history AS history
SET published_at = NULL
WHERE history.published_at IS NOT NULL
  AND history.version = (
      SELECT max(latest.version) FROM security_history AS latest WHERE latest.security_id = history.security_id
  );

UPDATE index_value_history AS history
SET published_at = NULL
WHERE history.published_at IS NOT NULL
  AND history.version = (
      SELECT max(latest.version) FROM index_value_history AS latest WHERE latest.index_value_id = history.index_value_id
  );
