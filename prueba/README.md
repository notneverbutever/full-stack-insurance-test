# Northgate Cover — how to run

Run every command below from this `prueba/` folder unless a step says otherwise.

## Option A: everything in containers (one command)

Requires Docker with Compose v2.

```bash
docker compose up --build
```

Open <http://localhost:8080>. The top bar shows **Connected** once the database, backend and frontend are healthy. The first build downloads Maven and npm packages and takes a few minutes.

- Stop: `docker compose down`. Data stays in the `pgdata` volume. `docker compose down -v` also deletes the data.
- Port in use: `FRONTEND_PORT=8081 docker compose up --build`, or `DB_PORT` for the database.

## Option B: without containers for the apps (dev loop)

The backend and frontend run on your machine with hot reload; only PostgreSQL runs in a container.

Requires Java 21, Node.js 24 with npm, and Docker (for the database and the backend tests). Maven is not needed: the wrapper `./mvnw` downloads it.

1. **Database.** From `prueba/`:
   ```bash
   docker compose up -d --wait db
   ```
   PostgreSQL 18 listens on `localhost:5432`, database, user and password `northgate`.
   To use your own PostgreSQL 18 instead, create that database and user, or point the backend at it with
   `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME`, `SPRING_DATASOURCE_PASSWORD`.

2. **Backend.** In a second terminal:
   ```bash
   cd src/backend
   ./mvnw spring-boot:run
   ```
   It listens on <http://localhost:8080>. Check it: `curl localhost:8080/api/status` returns `{"status":"UP","database":"UP"}`.

3. **Frontend.** In a third terminal:
   ```bash
   cd src/frontend
   npm ci
   npm start
   ```
   Open <http://localhost:4200>. `ng serve` forwards `/api` to the backend on port 8080 (`proxy.conf.json`), so the top bar shows **Connected**.

Stop the apps with Ctrl+C and the database with `docker compose stop db`.

Options A and B both use host port 8080 (Option A for the frontend, Option B for the backend), so run one at a time.

## Tests

| Part | Command | Notes |
|---|---|---|
| Backend | `cd src/backend && ./mvnw verify` | Unit and API tests; integration tests start a real PostgreSQL 18 with Testcontainers, so Docker must be running |
| Frontend | `cd src/frontend && npm test -- --watch=false` | Vitest unit and component tests |

Tests live next to the code (`src/backend/src/test`, `src/frontend/src/**/*.spec.ts`).
What was tested for each task, with results: [`tests/verification-log.md`](tests/verification-log.md).

## Configuration

| Variable | Used by | Default |
|---|---|---|
| `POSTGRES_DB`, `POSTGRES_USER`, `POSTGRES_PASSWORD` | db (Compose) | `northgate` |
| `SPRING_DATASOURCE_URL`, `_USERNAME`, `_PASSWORD` | backend | `jdbc:postgresql://localhost:5432/northgate`, `northgate`, `northgate` (Compose points the URL to `db`) |
| `SERVER_PORT` | backend | `8080` |
| `NORTHGATE_REVIEW_LIMIT` | backend | `500000.00`: quotes with an insured value above it need review. Steps to change it: [API contract §11](especificacion/api-contract.html#review-limit) |
| `NORTHGATE_TIME_ZONE` | backend | `UTC`: the zone that defines "today" for every agent and rule |
| `NORTHGATE_DEMO_CLOCK` | backend | `false` (`true` in Compose): shows the demo-date banner, which moves "today" forward so expired quotes and policies can be shown (D29). Held in memory: restarting the backend returns to the real date |
| `FRONTEND_PORT` | frontend (Compose) | `8080` |
| `DB_PORT` | db (Compose) | `5432` |

Specification and architecture: [`especificacion/`](especificacion/).
