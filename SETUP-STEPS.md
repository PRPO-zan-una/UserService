# Applying the UserService three-module restructure

This package contains a restructured source tree. It deliberately does not contain
`.git/`, so it will not overwrite the Git history of your existing checkout.

## 1. Create a working branch first

In your existing UserService repository:

```powershell
git checkout -b restructure-user-service
```

Keep the old `user-service/` directory until the new build succeeds.

## 2. Extract this ZIP to a temporary directory

Extract `UserService-restructured.zip`. Copy the extracted contents into the root
of your existing repository, merging directories and replacing the old root
README if desired. Do not copy or replace `.git/`.

The ZIP already contains:

- the root parent `pom.xml`;
- `user-api/`, `user-services/`, and `user-persistence/`;
- the Maven wrapper at the repository root;
- the updated OpenAPI file and API implementation;
- root `.gitignore` and `.dockerignore`;
- `deployment/` and `dev/` folders.

## 3. Check what changed from the existing project

| Existing file/location | New location/action |
|---|---|
| `user-service/pom.xml` | Replaced by root parent POM plus three child POMs |
| `user-service/mvnw` | Root `mvnw` |
| `user-service/mvnw.cmd` | Root `mvnw.cmd` |
| `user-service/.mvn/` | Root `.mvn/` |
| `user-service/src/main/resources/META-INF/openapi.yaml` | `user-api/src/main/resources/META-INF/openapi.yaml` |
| `user-service/src/main/resources/application.properties` | `user-api/src/main/resources/application.properties` |
| `user-service/src/main/java/si/prodriver/ApiResources.java` | Replaced by `user-api/src/main/java/si/prodriver/api/UporabnikVir.java` |
| `user-service/src/main/docker/*` | Updated Dockerfiles in `deployment/` |

The previous `GreetingResource.java` and its greeting tests are starter examples,
not part of the user API, so they are not copied.

The uploaded project had a second copy at `spec/openapi/openapi.yaml`. The
Maven generator currently reads the file under `src/main/resources/META-INF`.
Use the new canonical file under `user-api/` and remove the old `spec/` copy
only after checking that no GitHub Action or external script references it.

## 4. Check the module dependency direction

The modules are wired as follows:

```text
user-api
   |
   v
user-services
   |
   v
user-persistence
```

- `user-api` contains the REST resource, generated API interface and API DTOs.
- `user-services` is for business logic.
- `user-persistence` is for entities and repositories.

The original ZIP did not identify a database or include entities, repositories,
or a JDBC driver. The persistence POM is therefore a neutral foundation; choose
the database before adding a Quarkus ORM extension and driver.

## 5. Generate the OpenAPI sources

Run from the repository root:

```powershell
.\mvnw.cmd -pl user-api -am clean generate-sources
```

The generated interface and DTOs should appear under:

```text
user-api/target/generated-sources/openapi/src/main/java/
    si/prodriver/api/UporabnikApi.java
    si/prodriver/api/model/
        Uporabnik.java
        UporabnikInput.java
        Avto.java
        AvtoInput.java
```

The explicit operation IDs are:

- `getUporabnikById`
- `createUporabnik`
- `updateUporabnikAvto`

`UporabnikVir.java` is already updated to implement these names. If you change
an operation ID later, update the implementation to match the newly generated
signature. Never edit generated files under `target/`.

## 6. Build the whole Maven reactor

From the repository root:

```powershell
.\mvnw.cmd clean package
```

All four reactor entries (the root parent plus the three modules) should succeed.

## 7. Run the Quarkus API

First install the application and its two internal module dependencies:

```powershell
.\mvnw.cmd -pl user-api -am install -DskipTests
```

Then:

```powershell
cd user-api
..\mvnw.cmd quarkus:dev
```

The configured base URL is `http://localhost:8083/api/v1`.

Note: the three resource methods currently throw `UnsupportedOperationException`
as placeholders. This package reorganizes the project and aligns the generated
API names; it does not implement user creation, lookup, or vehicle persistence.

## 8. Delete the old module only after successful verification

After OpenAPI generation and `clean package` both succeed, remove the old
`user-service/` directory. Do not remove the root `.git/` directory.

## 9. Commit and open a PR

From the repository root:

```powershell
git status
git add -A
git commit -m "Restructure UserService into three Maven modules"
git push -u origin restructure-user-service
```

Open a PR from `restructure-user-service` into the repository's default branch
and link the relevant issue in the PR description (for example, `Closes #123`).
