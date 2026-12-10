# UrbanCart reporting

UrbanCart is a read-only Spring Boot API and static dashboard for the existing PostgreSQL
e-commerce database. It does not create, update, or delete business records.

## Requirements

- Java 17 or newer
- PostgreSQL credentials with read access to the report views and the explicitly allowlisted
  table columns

## Local setup

From the repository root, copy `api/.env.example` to `api/.env` and set
`SUPABASE_DB_URL`, `SUPABASE_DB_USER`, and `SUPABASE_DB_PASSWORD` to a database account
with the required read-only access. Keep real values out of source control. Spring Boot
imports the optional `.env` properties file when run from `api/`; process environment
variables take precedence.

From `api/`, run tests and start the local app:

```powershell
.\mvnw.cmd -B verify
.\mvnw.cmd spring-boot:run
```

The app and dashboard are at `http://localhost:8080/`; OpenAPI documentation is at
`http://localhost:8080/swagger-ui/index.html`. Without the `staging` profile, HTTP
authentication is disabled. Do not expose this non-staging configuration to an untrusted
network.

## Render staging configuration

Render is not currently configured or verified for this repository; no deployment or
staging URL is claimed. If configuring a Render Web Service, set runtime variables in that
service's **Environment** settings (not in committed files or the build command):

| Variable | Purpose |
| --- | --- |
| `SPRING_PROFILES_ACTIVE` | Set to `staging` to require authentication. |
| `URBANCART_STAGING_USERNAME` | Externally supplied staging HTTP Basic username. |
| `URBANCART_STAGING_PASSWORD` | Externally supplied staging HTTP Basic password; Spring Security encodes it with its configured password encoder. |
| `SUPABASE_DB_URL` | JDBC URL for the existing PostgreSQL database. |
| `SUPABASE_DB_USER` | Database user with the required read-only grants. |
| `SUPABASE_DB_PASSWORD` | Password for that database user. |

Mark credentials as secret values in Render, use unique credentials, and use HTTPS. With
the `staging` profile enabled, missing staging username or password prevents startup, and
HTTP Basic protects every endpoint except `GET /actuator/health`, which is public for
Render's health probe. The dashboard, API, other actuator endpoints, and OpenAPI
documentation require HTTP Basic. Database credentials are separate from the staging login.
The application configures its JDBC pool and transactions as read-only, but this is not a
substitute for least-privilege database grants: use a separately provisioned database role
with only the required `SELECT` access. See [`database/README.md`](database/README.md)
before applying the optional DBA-reviewed grants.

Render build, start, port binding, and live database connectivity have not been verified.
Confirm those service settings and run the authenticated staging and read-only database
checks before treating a deployment as ready.

## API

- `GET /api/v1/reports` lists report metadata.
- `GET /api/v1/reports/{reportId}` runs a report.
- `GET /api/v1/tables` lists the fixed table-browser allowlist.
- `GET /api/v1/tables/{tableId}` reads a bounded, sorted and filtered page.

Report and table results are read-only and capped at 500 and 100 rows per request,
respectively. Filter values are bound parameters; table and column identifiers are selected
from server-side allowlists.

## Database assets

`database/postgres/reporting/` contains SQL view definitions for DBA review and a narrowly
scoped grant script for a separately provisioned `urbancart_api` role. These scripts are not
run automatically by the application. Review `database/README.md` before applying them.

## Design and verification

The API uses constructor-injected report definitions, a registry, services, and JDBC
repositories. It uses no ORM, write endpoints, or runtime SQL provided by callers. Spring
Security HTTP Basic is enabled only with the staging profile. Unit tests run as part of
`verify`; the live database smoke tests are disabled by default. From `api/`, opt into the
live read-only connection and API checks with
`.\mvnw.cmd "-Durbancart.smoke=true" "-Dtest=SupabaseSmokeTest,ReadOnlyApiSmokeTest" test`.