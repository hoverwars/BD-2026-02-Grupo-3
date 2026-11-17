# Running the backend

The backend is a Spring Boot application (Java 25, Maven) located in `src/back`.

## Prerequisites

- JDK 25

Maven does **not** need to be installed: the project ships the Maven Wrapper (`mvnw` on Linux/macOS/Git Bash, `mvnw.cmd` on Windows), which downloads the right Maven version on first use (internet required the first time).

Check your installation:

```bash
java -version
```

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
