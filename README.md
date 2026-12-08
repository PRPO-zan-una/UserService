# UserService

UserService is organized as a three-module Maven project.

## Modules

- `user-api`: Quarkus REST application, OpenAPI definition, generated interfaces and API DTOs.
- `user-services`: application/business logic. It depends on `user-persistence`.
- `user-persistence`: database entities and repositories.

The dependency direction is:

```text
user-api -> user-services -> user-persistence
```

`user-services` and `user-persistence` must not depend on the API module or its generated REST DTOs.

## Versions retained from the uploaded project

- Java 21
- Quarkus 3.40.1.2
- OpenAPI Generator 7.26.0

## OpenAPI source of truth

The canonical OpenAPI file is:

`user-api/src/main/resources/META-INF/openapi.yaml`

The three operations now have explicit operation IDs:

- `getUporabnikById`
- `createUporabnik`
- `updateUporabnikAvto`

The Maven plugin generates `UporabnikApi` in `si.prodriver.api` and models in
`si.prodriver.api.model`.

Do not edit files under `user-api/target/generated-sources`; change the YAML
and regenerate instead.

## Build and run (Windows PowerShell)

From the repository root:

```powershell
.\mvnw.cmd -pl user-api -am clean generate-sources
.\mvnw.cmd clean package
```

Run the Quarkus application:

```powershell
cd user-api
..\mvnw.cmd quarkus:dev
```

The configured base URL is `http://localhost:8083/api/v1`.

## Important implementation notes

- The existing uploaded project did not contain a database configuration,
  JDBC driver, persistence entity or repository implementation. Therefore the
  persistence module is a structural foundation only. Select the actual
  database before adding the matching Quarkus ORM extension and JDBC driver.
- `UporabnikVir` contains temporary `UnsupportedOperationException` stubs.
  It establishes the generated API contract; business logic still needs to be
  implemented in `user-services`.
- The old Quarkus starter `GreetingResource` and its greeting tests are not
  carried over because they are unrelated to the UserService API.
- Dockerfiles are in `deployment/` and expect the Docker build context to be
  the repository root.
