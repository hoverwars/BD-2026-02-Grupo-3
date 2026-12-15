# Running the backend

The backend is a Spring Boot application (Java 25, Maven) located in `src/back`.

## Prerequisites

- JDK 25

Maven does **not** need to be installed: the project ships the Maven Wrapper (`mvnw` on Linux/macOS/Git Bash, `mvnw.cmd` on Windows), which downloads the right Maven version on first use (internet required the first time).

Check your installation:

```bash
java -version
```

## Database

The backend needs a MySQL 8+ server. Create the database and user matching the defaults of `application.yml`:

```sql
CREATE DATABASE aviacion;
CREATE USER 'flights'@'%' IDENTIFIED BY 'flights';
GRANT ALL PRIVILEGES ON aviacion.* TO 'flights'@'%';
```

The migrations create a trigger. With the binary log enabled (the MySQL default), the server only lets
the `flights` user do it after this statement, run as `root`:

```sql
SET PERSIST log_bin_trust_function_creators = 1;
```

If the application already failed to start on migration `V12` (error 1419), also remove what that
attempt left before starting it again:

```sql
DROP TABLE aviacion.HistorialRetraso;
DELETE FROM aviacion.flyway_schema_history WHERE version = '12';
```

Override the defaults with environment variables:

| Variable      | Default     |
|---------------|-------------|
| `DB_HOST`     | `localhost` |
| `DB_PORT`     | `3306`      |
| `DB_NAME`     | `aviacion`  |
| `DB_USER`     | `flights`   |
| `DB_PASSWORD` | `flights`   |

The schema is created by Flyway at startup from `src/back/src/main/resources/db/migration/V<n>__<description>.sql`.
To change the schema, add a new migration file; never edit one that has already been applied.
Queries are written by hand with Spring's `JdbcClient` (no ORM).

## Start the application

```bash
cd src/back
./mvnw spring-boot:run
```

On Windows (PowerShell / cmd), use `.\mvnw.cmd` instead of `./mvnw`.

The API is then available at `http://localhost:8080`.

Quick check:

```bash
curl http://localhost:8080/api/hello
```

## Swagger (development only)

Swagger UI is enabled **only** when the environment variable `ENVIRONMENT` is set to `DEV`.
Without it (or with any other value, e.g. `PROD`), Swagger and the OpenAPI docs are disabled.

Bash:

```bash
ENVIRONMENT=DEV ./mvnw spring-boot:run
```

PowerShell:

```powershell
$env:ENVIRONMENT = "DEV"
.\mvnw.cmd spring-boot:run
```

Then open:

- Swagger UI: `http://localhost:8080/swagger-ui.html`
- OpenAPI JSON: `http://localhost:8080/v3/api-docs`

## Run the tests

Tests start an embedded MariaDB (MySQL-compatible, via MariaDB4j) on a free port and apply the Flyway migrations on it. No Docker or local MySQL is needed; the MariaDB binaries are downloaded from Maven on first use.

```bash
cd src/back
./mvnw test
```

## Build a runnable jar

```bash
cd src/back
./mvnw clean package
java -jar target/flights-0.0.1-SNAPSHOT.jar
```
