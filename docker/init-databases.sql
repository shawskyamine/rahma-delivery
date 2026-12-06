-- ============================================================
-- Rahma Delivery — initial databases
-- Runs once, when the Postgres data volume is empty.
-- Re-runnable is NOT expected: if you change this file later,
-- run `docker compose down -v` first (destroys dev data).
-- ============================================================

CREATE DATABASE rahma_user;
CREATE DATABASE rahma_donation;
CREATE DATABASE rahma_inventory;
CREATE DATABASE rahma_beneficiary;
CREATE DATABASE rahma_matching;
CREATE DATABASE rahma_delivery;
CREATE DATABASE rahma_tracking;
CREATE DATABASE rahma_notification;
CREATE DATABASE rahma_ai;

-- PostGIS in every database that does geographic queries.
\c rahma_inventory
CREATE EXTENSION IF NOT EXISTS postgis;

\c rahma_beneficiary
CREATE EXTENSION IF NOT EXISTS postgis;

\c rahma_delivery
CREATE EXTENSION IF NOT EXISTS postgis;

\c rahma_tracking
CREATE EXTENSION IF NOT EXISTS postgis;