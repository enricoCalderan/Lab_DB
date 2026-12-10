-- Runsetup for Task 4

-- This script deletes everything in your database
\set QUIET true
SET client_min_messages TO WARNING; -- Less talk please.
-- This script deletes everything in your database
DROP SCHEMA public CASCADE;
CREATE SCHEMA public;
GRANT ALL ON SCHEMA public TO CURRENT_USER;
-- This line makes psql stop on the first error it encounters
-- You may want to remove this when running tests that are intended to fail
\set ON_ERROR_STOP ON
SET client_min_messages TO NOTICE; -- More talk
\set QUIET false


-- To reduce the output volume, we enter quiet mode here
\set QUIET true
\ir tables.sql
\ir views.sql
\ir triggers.sql
\ir inserts.sql
\set QUIET false

\ir JSON_view.sql
\ir JSON_view_test.sql