# UrbanCart system architecture

UrbanCart is a single Spring Boot application that serves a same-origin reporting dashboard and read-only JSON API. The API reads an existing PostgreSQL database; the application does not create or change business records.

**Editable Eraser diagram:** [system-architecture.eraserdiagram](./system-architecture.eraserdiagram) (open the file in VS Code with Eraser Diagrams to preview or edit).

<!-- mermaid-checked: no \n, no em-dash/en-dash, no {} in labels, subgraphs are id["label"], arrows are -->|"label"|, all subgraphs closed by end, ids unique -->
```mermaid
flowchart LR
    subgraph Client["Browser client"]
        User["Analyst"]
        Dashboard["UrbanCart dashboard"]
    end
    subgraph App["One Spring Boot application"]
        Assets["Static HTML CSS ES modules"]
        Reports["Reports REST API"]
        Tables["Table browser REST API"]
        ReportLogic["Report registry and service"]
        TableLogic["Table catalog and service"]
        Jdbc["Read-only JDBC access"]
        Cache["Caffeine report cache"]
        Guard["Profile security and response headers"]
    end
    subgraph Data["Existing PostgreSQL"]
        Views["Reporting views in public"]
        BaseTables["Allowlisted public tables"]
    end

    User -->|"opens same-origin app"| Dashboard
    Dashboard -->|"loads dashboard assets"| Assets
    Dashboard -->|"requests report JSON"| Guard
    Dashboard -->|"requests table JSON"| Guard
    Guard --> Reports
    Guard --> Tables
    Reports --> ReportLogic
    Tables --> TableLogic
    ReportLogic -->|"registered SQL and parameters"| Jdbc
    TableLogic -->|"allowlisted columns and bound filters"| Jdbc
    ReportLogic -.->|"cached for five minutes"| Cache
    Jdbc -->|"read-only SELECT"| Views
    Jdbc -->|"read-only SELECT"| BaseTables
```

## How a request moves

1. The dashboard is served as HTML, CSS, and JavaScript modules from the same Spring Boot process as the API. Its report, table-browser, filter, chart, and CSV-export modules call `/api/v1` with same-origin requests.
2. Report requests resolve an application-registered report definition. The API validates declared parameters, executes its fixed SQL through JDBC, and caches report results for up to five minutes.
3. Table-browser requests resolve a fixed server-side table and column catalog. Filter operators and typed values are validated; identifiers come from the catalog and filter values are bound separately from SQL.
4. Both query paths use read-only JDBC transactions against the existing database. Report responses are capped at 500 rows; table pages are capped at 100 rows.

## Runtime boundaries and safeguards

| Boundary | What runs there | Notes |
| --- | --- | --- |
| Browser | Dashboard UI | Static assets are packaged with the API; no separate frontend service or external runtime API is required. |
| Application | Spring Boot 4.2, Java 17+, Spring MVC and Spring JDBC | One process serves UI assets, API routes, OpenAPI UI, and the exposed health/info actuator endpoints. |
| Report path | Registered report definitions, registry, service, parameter parser, JDBC repository | SQL is application-defined; the Caffeine cache is bounded to 500 entries and expires after five minutes. |
| Table path | Table browser controller/service, fixed table catalog, filter parser and SQL builder, JDBC repository | Only catalogued tables and columns can be selected. |
| Database | Existing PostgreSQL `public` schema | Connection is configured with `SUPABASE_DB_URL`, `SUPABASE_DB_USER`, and `SUPABASE_DB_PASSWORD`. Application read-only settings complement, but do not replace, least-privilege database grants. |

## Security and operations

- The staging profile requires HTTP Basic for the dashboard and API; only `GET /actuator/health` is public. Staging credentials must be supplied outside source control. The non-staging profile permits requests without authentication, so it must not be exposed to an untrusted network.
- A response-header filter sets Content Security Policy and other browser security headers. API failures are mapped to problem responses without returning SQL, connection details, or exception messages.
- At startup, a validator checks that the reporting views required by registered reports exist. The app does not apply schema changes or database scripts; the optional view and grant scripts under `database/postgres/reporting/` require operator/DBA review.
- The runtime database connection is PostgreSQL. No separate cache server, message broker, or external runtime service is part of the current application design.
