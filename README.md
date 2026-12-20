# UserService

UserService je organiziran kot trimodulni projekt Maven.

## Moduli

* `user-api`: aplikacija Quarkus REST, definicija OpenAPI, generirani vmesniki in DTO-ji API-ja.
* `user-services`: aplikacijska/poslovna logika. Odvisen je od modula `user-persistence`.
* `user-persistence`: podatkovne entitete in repozitoriji.

Smer odvisnosti je:

```text
user-api -> user-services -> user-persistence

```

## Različice

* Java 21
* Quarkus 3.40.1.2
* OpenAPI Generator 7.26.0

## Gradnja in zagon (Windows PowerShell)

Iz korenske mape repozitorija:

```powershell
.\mvnw.cmd -pl user-api -am clean generate-sources
.\mvnw.cmd clean package

```

Zagon aplikacije Quarkus:

```powershell
cd user-api
..\mvnw.cmd quarkus:dev

```