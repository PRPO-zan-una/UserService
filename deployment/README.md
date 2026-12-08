# Deployment files

The Dockerfiles in this directory expect the Docker build context to be the
repository root, not `user-api/`.

Build the Quarkus application first:

```powershell
.\mvnw.cmd -pl user-api -am package
```

Then build the JVM image from the repository root:

```powershell
docker build -f deployment/Dockerfile.jvm -t quarkus/user-service-jvm .
```

The application is configured to listen on port 8083. Map that port when
running the container, for example:

```powershell
docker run --rm -p 8083:8083 quarkus/user-service-jvm
```
