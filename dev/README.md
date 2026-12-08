# Local development

Run these commands from the repository root.

Generate the OpenAPI interfaces and models:

```powershell
.\mvnw.cmd -pl user-api -am clean generate-sources
```

Build the complete multi-module project:

```powershell
.\mvnw.cmd clean package
```

Run the Quarkus API in development mode:

```powershell
cd user-api
..\mvnw.cmd quarkus:dev
```

The API server is configured at `http://localhost:8083/api/v1`.
