# Day 26 — Spring Boot Web + Actuator + `@ConfigurationProperties` + Profiles + `--debug`

## Components
- **Starters**: `spring-boot-starter-web` + `spring-boot-starter-actuator`
- **`AppConfigProperties`** (`@ConfigurationProperties(prefix = "app.store")`): externalises `storeName`, `environmentTag`, and `maxBatchLimit`.
- **Profiles**:
  - `dev` (`application-dev.properties`): `PharmaCare Dev Sandbox` / `DEV` / `25`
  - `prod` (`application-prod.properties`): `PharmaCare Production Store` / `PROD` / `500`
- **Endpoints**:
  - `GET http://localhost:8085/api/store/config`
  - `GET http://localhost:8085/actuator/health`
  - `GET http://localhost:8085/actuator/conditions`

## Run Commands
### 1. Run with `dev` profile (default) + auto-configuration report (`--debug`)
```powershell
cd "Daily Task\Day 26"
mvn -o spring-boot:run "-Dspring-boot.run.arguments=--debug"
```

### 2. Switch to `prod` profile + auto-configuration report (`--debug`)
```powershell
cd "Daily Task\Day 26"
mvn -o spring-boot:run "-Dspring-boot.run.profiles=prod" "-Dspring-boot.run.arguments=--debug"
```
