# Database assets

The API targets an existing PostgreSQL database and never runs schema setup on startup.
`spring.sql.init.mode=never` is set deliberately. The report SQL below is an optional,
operator-reviewed set of views; the API currently reads the existing public reporting
views and base tables identified by the read-only inventory.

## Reporting views

The ten `Rxx_*.sql` files create or replace the matching `public.v_*` reporting views. They
use only the verified `public` schema tables and existing stock-status function. Run them
manually, in numeric order, as an authorized database owner after reviewing the diff against
the current database. The application does not execute these scripts.

## Read-only API role

`R99_api_readonly_role.sql` grants `USAGE` on `public` and `SELECT` on the reporting views
and only the base-table columns used by reports and the browser. It assumes that a DBA has
separately provisioned a non-login role named `urbancart_api` and that the executing role
owns or has authority to grant access to every listed object. It does not create a login,
assign a password, grant membership, or grant privileges to Supabase `anon` or
`authenticated`.

Review and run this grant script only after all referenced views exist and the role has been
provisioned. Never put database credentials in SQL files or source control. The API itself
sets its JDBC pool to read-only and uses read-only transactions; database grants remain the
authoritative security boundary.