-- =====================================================================
-- VRS: create the application schema/user (run ONCE, as SYSTEM or another DBA)
-- Connect to the pluggable database first, not the root container:
--   Oracle 21c XE  -> service XEPDB1
--   Oracle 23ai Free -> service FREEPDB1
--   e.g. sqlplus system@//localhost:1521/FREEPDB1 @create_user.sql
-- Change the password before running. Never commit a real password.
-- =====================================================================

CREATE USER vrs IDENTIFIED BY "ChangeMe_Vrs1"
  DEFAULT TABLESPACE users
  QUOTA 100M ON users;

GRANT CREATE SESSION, CREATE TABLE, CREATE TRIGGER, CREATE SEQUENCE, CREATE VIEW TO vrs;

-- Then connect as VRS and run schema.sql followed by seed.sql:
--   sqlplus vrs@//localhost:1521/FREEPDB1
--   @schema.sql
--   @seed.sql
