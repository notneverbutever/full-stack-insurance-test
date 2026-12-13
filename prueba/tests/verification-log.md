# Verification log — tests run per task

> **This is not a QA test.** It is the developer's record of the checks run while building each task: the automated tests added and the manual checks made, with their results. It shows what was verified and how. It does not replace an independent QA pass against the acceptance criteria.

**Where the tests live:** next to the code, as the statement allows (README explains where).
- Backend: `src/backend/src/test/java/…` → `cd src/backend && ./mvnw verify` (needs Docker running for Testcontainers).
- Frontend: `src/frontend/src/**/*.spec.ts` → `cd src/frontend && npm test -- --watch=false`.

How to run the app for manual checks: [`../README.md`](../README.md).

---

## Epic 0 — Application foundation

### Summary

| Task | Automated tests added | Manual checks | Result | Defects found |
|---|---|---|---|---|
| T0.1 | 2 backend | Backend run locally, status called | Pass | — |
| T0.2 | 6 backend (+1 updated) | Database stopped and started under a running backend | Pass | — |
| T0.3 | — (document) | HTML parses | Pass | — |
| T0.4 | 4 frontend | Pages rendered in headless Chrome | Pass | — |
| T0.5 | 8 frontend | Full stack with database down and backend down | Pass | 1, fixed before commit |
| T0.6 | — (infrastructure) | Clean build and start with Compose; restart | Pass | 1, found in the Epic 0 run, fixed |
| T0.7 | — (document) | Written steps followed literally | Pass | — |
| T0.8 | 6 backend | Covered in the Epic 0 run | Pass | — |
| T0.9, T0.10 | — (documents) | Not recorded in this log (done before it was started) | — | — |
| T0.11 | — (document) | HTML parses; page rendered; cross-references checked | Pass | 2, fixed before commit |
| **Epic 0 run** | — | End to end on a fresh volume | Pass | see T0.6 |

**Totals at the end of Epic 0:** backend 13 tests, frontend 12 tests, all passing.

### T0.1 — Backend starts and answers "is it running?" (S0.1)

| Check | How | Result |
|---|---|---|
| `GET /api/status` answers success | MockMvc test `statusAnswersUp` | 200, `{"status":"UP"}` |
| Actuator health is up | MockMvc test `actuatorHealthIsUp` | 200, `UP` |
| AC1: starts locally without errors | `./mvnw spring-boot:run` | Started in 0.56 s, no errors |
| AC2: answers "is it running?" | `curl localhost:8080/api/status` | `{"status":"UP"}` |

`./mvnw verify`: 3 tests, 0 failures.

### T0.2 — Backend connects to the database; status reports it up or down (S0.2)

| Check | How | Result |
|---|---|---|
| Up when the database answers | Unit `StatusServiceTests.upWhenDatabaseAnswers` (mocked `DataSource`) | `UP/UP` |
| Down when the database can't be reached | Unit `downWhenDatabaseCannotBeReached` (connection throws) | `DOWN/DOWN` |
| Down when the connection is not valid | Unit `downWhenConnectionIsNotValid` | `database: DOWN` |
| Endpoint still answers 200 when the database is down | `@WebMvcTest StatusControllerTests` | 200, `DOWN/DOWN` |
| AC1, AC2 against a real PostgreSQL 18 | `StatusIntegrationTests` (Testcontainers) | `UP/UP`; health 200 |
| Whole context starts with a database | `BackendApplicationTests.contextLoads` (Testcontainers) | Pass |
| Real app, database up | `docker compose up db` + `spring-boot:run`, `curl` | `UP/UP`, health 200; Flyway connected to PostgreSQL 18.7 |
| Real app, database stopped | `docker compose stop db`, `curl` | `DOWN/DOWN` in 0.02 s; health 503 |
| Real app, database back | `docker compose start db`, `curl` | `UP/UP` without restarting the backend |

`./mvnw verify`: 7 tests, 0 failures.

### T0.3 — Database choice and reason written down (S0.2 AC3)

Document task (`especificacion/architecture.html` §5.0). Checked that the page parses as HTML and that the traceability row points to §3 A2 and §5.0.

### T0.4 — Home page with Northgate Cover name and placeholders (S0.3)

| Check | How | Result |
|---|---|---|
| Name and navigation (Home, Quotes, Policies) | `app.spec.ts` | Pass |
| AC2: home shows Quotes and Policies placeholders | `app.spec.ts` | Pass |
| `/quotes` and `/policies` open their placeholder page | `app.spec.ts` (2 cases) | Pass |
| Production build | `ng build` | Pass, about 60 kB transferred on first load |
| AC1: opens in the browser | `ng serve` + headless Chrome screenshots of `/` and `/quotes` | Rendered as designed |

`ng test`: 4 tests, 0 failures.

### T0.5 — Home page shows "connected" / "not connected" (S0.4)

| Check | How | Result |
|---|---|---|
| Connected when backend and database are UP | `status.service.spec.ts` (HTTP mocked) | `connected` |
| Not connected when the database is DOWN | `status.service.spec.ts` | `not-connected` |
| Not connected on network error | `status.service.spec.ts` | `not-connected` |
| Not connected on an error response (502) | `status.service.spec.ts` | `not-connected` |
| Badge texts: Checking…, Connected, Not connected | `connection-status.spec.ts` (3 cases) | Pass |
| Badge shown on the home page | `app.spec.ts` | Pass |
| AC1 end to end | Database + backend + `ng serve`, screenshot | "Connected" (green) |
| Database stopped | `docker compose stop db`, screenshot | "Not connected" (red) |
| AC2: backend stopped | Backend killed; proxy returned 502; screenshot | "Not connected" (red) |

`ng test`: 12 tests, 0 failures.

**Defect found and fixed before commit:** the first status check waited for a timer tick, so the badge stayed on "Checking…" longer than needed (caught by the `app.spec.ts` test). Fixed: the first check now runs immediately on load, then every 10 s.

### T0.6 — One command starts everything (S0.5)

| Check | How | Result |
|---|---|---|
| Clean machine | `docker compose down -v`, `docker compose build --no-cache` | Both images built |
| All services healthy | `docker compose up -d --wait`, `docker compose ps` | db, backend, frontend `healthy` |
| Status through nginx | `curl localhost:8080/api/status` | `UP/UP` |
| Direct link to a frontend route | `curl localhost:8080/policies` | 200 (served by `index.html`) |
| AC1: home page shows "connected" | Headless Chrome screenshot of `localhost:8080` | "Connected" |
| Restart keeps data volume | `docker compose down` then `up`; `docker volume ls` | Healthy again; `pgdata` kept |
| Image sizes | `docker image ls` | backend 399 MB, frontend 92 MB |

**Defect found in the Epic 0 run, fixed in `9ea517e`:** with the backend container stopped, nginx waited its default 60 s before answering 504, so any future screen would hang for a minute. Fixed with `proxy_connect_timeout 3s`. Retest: 504 after 3.01 s; status back to `UP/UP` after the backend restarted.

### T0.7 — Run without containers, following written steps (S0.5)

Followed `prueba/README.md` Option B exactly as written:

| Step | Result |
|---|---|
| `docker compose up -d --wait db` | Database healthy |
| `./mvnw spring-boot:run` | `curl localhost:8080/api/status` → `UP/UP` |
| `npm ci && npm start` | `curl localhost:4200/api/status` → `UP/UP` (through the dev proxy) |
| `npm test -- --watch=false` | 12 tests passed |

### T0.8 — Every API error in one machine-readable format (S1.3 AC3 groundwork)

| Check | How | Result |
|---|---|---|
| Invalid input lists every field error at once | `ApiExceptionHandlerTests.invalidInputListsEveryFieldError` | 400, `problem+json`, `VALIDATION_FAILED`, `errors[]` for both fields with their messages |
| Body that is not JSON | `unreadableBodyIsMalformedRequest` | 400, `MALFORMED_REQUEST` |
| Unknown endpoint | `unknownEndpointIsNotFound` | 404, `NOT_FOUND` |
| Wrong HTTP method | `wrongMethodIsMethodNotAllowed` | 405, `METHOD_NOT_ALLOWED` |
| Business refusal keeps its status, code and detail | `businessRefusalKeepsItsStatusCodeAndDetail` | 409, `QUOTE_ALREADY_ISSUED`, detail kept |
| Unexpected error hides internals | `unexpectedErrorHidesInternals` | 500, `INTERNAL_ERROR`, internal message not exposed |

`./mvnw verify`: 13 tests, 0 failures.

### T0.11 — API contract page

Document task (`especificacion/api-contract.html`). Checks: the page parses as HTML; rendered in headless Chrome; error shape compared with the live T0.8 responses.

**Found and fixed before commit:** (1) the contract listed an `instance` property the running backend does not send; removed so the contract matches the code. (2) Two cross-references pointed to unnumbered subsections, and the sticky menu covered headings when following a link; both fixed.

### Epic 0 end-to-end run

Run after T0.8 on a fresh data volume (`docker compose down -v`, then `docker compose up --build -d --wait`).

| Check | Result |
|---|---|
| All three containers healthy | Pass |
| `GET /api/status` | `{"status":"UP","database":"UP"}` |
| `GET /` and `GET /policies` | 200, `text/html` |
| `GET /api/nope` | 404, `application/problem+json`, `"code":"NOT_FOUND"` |
| `POST /api/status` | 405, `application/problem+json`, `"code":"METHOD_NOT_ALLOWED"`, `Allow: GET` |
| Database stopped / started | `DOWN/DOWN`, badge "Not connected" / `UP/UP`, badge "Connected" |
| Backend stopped / started | 504, badge "Not connected" / `UP/UP`, badge "Connected" |
| Backend tests | 13, 0 failures |
| Frontend tests | 12, 0 failures |

One defect found (nginx 60 s wait, see T0.6), fixed and retested.

---

## Epic 1 — Quoting

### Summary

| Task | Automated tests added | Manual checks | Result | Defects found |
|---|---|---|---|---|
| T1.1 | 29 backend (unit) | Expected values recomputed independently | Pass | — |
| T1.2 | 17 backend (unit + integration), 8 frontend | API through nginx; database rows; form submitted in a real browser | Pass | 1 found in the manual run, fixed before commit; 1 test mock fixed |

### T1.1 — Same premium for every business type and insured value (S1.1)

Pure domain class `RatingCalculator` (no Spring, no database, A5), tested in `RatingCalculatorTests`.

| Check | Cases | Result |
|---|---|---|
| AC1–AC4: the four PO examples | Office 100,000.00 → 150.00 · Retail shop 500,000.00 → 1,050.00 · Workshop 600,000.00 → 2,970.00 · Office 512,345.67 → 676.30 | Pass |
| AC1: rate of each business type | All four types at 100,000.00 → 150.00 (minimum), 210.00, 340.00, 450.00 | Pass |
| AC2: loading only **above** 500,000.00 | Restaurant 500,000.00 → 1,700.00 and 500,000.01 → 1,870.00; Office 500,000.01 → 660.00; maximums Restaurant 2,000,000.00 → 7,480.00, Workshop 2,000,000.00 → 9,900.00 | Pass |
| AC3: never below 150.00 | Minimum insured value 10,000.00 (Office, Workshop); just below / at / above the point where the minimum stops applying (Office 124,999.99 / 125,000.00 / 125,004.17 → 150.01; Retail shop 71,428.57 / 71,430.00 / 71,431.00 → 150.01) | Pass |
| AC4, D7: half away from zero | Retail shop 71,450.00 → 150.045 → 150.05; 419.753… → 419.75; 259.259… → 259.26; 6,111.111… → 6,111.11 | Pass |
| D8: rounded once at the end | Office 512,345.67 → 676.30 (rounding the base first would give 676.29) | Pass |
| Always two decimals; same input → same premium (`600000` and `600000.00` alike) | 2 tests | Pass |
| Missing type or value, or a value ≤ 0, is refused | 1 test (3 assertions) | Pass |

**Independent check:** all 24 expected premiums in the tests were recomputed with Python `decimal` (`ROUND_HALF_UP`), outside the Java code: 0 mismatches. The same script confirmed that rounding the base first gives 676.29, so the D8 test can tell the two methods apart.

`./mvnw verify`: 42 tests, 0 failures.

T1.1 has no endpoint or screen yet: T1.2 uses the calculator to price a quote created by the agent.

### T1.2 — Agent creates a valid quote and sees its premium, term and last valid date (S1.2 AC1, AC6–AC8)

**Automated, backend** (`./mvnw verify`: 59 tests, 0 failures):

| Check | Test | Result |
|---|---|---|
| Term ends the day before the same date a year later; days counted (365/366) | `TermTests` (7 cases), incl. 15 Mar 2027 → 14 Mar 2028 (AC8 example), 28 Feb 2027 → 27 Feb 2028 | Pass |
| T4 / D27: 29 Feb 2028 → 28 Feb 2029 (366 days) | `TermTests` | Pass |
| AC7: last valid date = C+29; Open through C+29, Expired at C+30 (D9) | `QuoteTests` (3) | Pass |
| AC1, AC6–AC8 end to end on PostgreSQL, today fixed at 10 Mar 2027 | `QuoteApiIntegrationTests.createsAQuoteAndShowsPremiumTermAndLastValidDate`: 201, relative `Location`, premium 2,970.00, term end 14 Mar 2028, last valid 8 Apr 2027, creator recorded, server-set `createdAt` | Pass |
| Saved quote opens again at its `Location`; insured value sent as a number comes back as `"250000.00"` | `savedQuoteCanBeOpenedAgainAtItsLocation` | Pass |
| Leap-day start through the API | `leapDayStartEndsOn28February` | Pass |
| Names saved without surrounding spaces | `namesAreSavedWithoutSurroundingSpaces` | Pass |
| Missing fields refused together, as Problem Details | `missingFieldsAreRefusedTogetherAndNothingIsSaved`: 400, 5 field errors | Pass |
| Unknown quote | `unknownQuoteIsNotFound`: 404 `QUOTE_NOT_FOUND` | Pass |
| Status reports `today`; the configured zone decides it (23:30 UTC = next day in Madrid, OS6) | `StatusServiceTests.reportsTodayInTheConfiguredZone`, `StatusControllerTests`, `StatusIntegrationTests` | Pass |

**Automated, frontend** (`ng test`: 20 tests, 0 failures):

| Check | Test | Result |
|---|---|---|
| Form asks for business name, type (four options), insured value, start date, creator name | `quote-new.spec.ts` | Pass |
| Submit sends the contract payload (insured value trimmed) and opens `/quotes/{id}` | `quote-new.spec.ts` | Pass |
| A refusal is shown at the top, typed values kept, button re-enabled | `quote-new.spec.ts` | Pass |
| Backend unreachable → "cannot be reached" message | `quote-new.spec.ts` | Pass |
| Detail shows premium €2,970.00, insured value, term "15 Mar 2027 – 14 Mar 2028", valid until 8 Apr 2027, creator, state | `quote-detail.spec.ts` | Pass |
| Unknown quote shows the API's message | `quote-detail.spec.ts` | Pass |
| `POST /api/quotes`, `GET /api/quotes/{id}` | `quote.service.spec.ts` (2) | Pass |

**Manual, full stack in Compose** (real date 13 Dec 2026):

| Check | Result |
|---|---|
| `GET /api/status` | `{"status":"UP","database":"UP","today":"2026-12-13"}` |
| `POST /api/quotes` Workshop 600,000.00, start 15 Mar 2027 | 201; premium `2970.00`; term end `2028-03-14`; last valid `2027-01-11` (13 Dec + 29) |
| `POST /api/quotes` Office 512,345.67 (sent as a number), start 29 Feb 2028 | premium `676.30`; term end `2029-02-28` |
| `GET /api/quotes/999999` | 404 `QUOTE_NOT_FOUND`, `problem+json` |
| Database | Flyway `V1 create quote` applied; rows match the API answers |
| Screens | Form and detail rendered as designed (headless Chrome screenshots) |
| **Form submitted in a real browser** (headless Chrome driven via the DevTools protocol): Retail shop 500,000.00, start 5 Jan 2027 | Landed on `/quotes/4`: premium €1,050.00 (no loading at exactly 500,000), term 5 Jan 2027 – 4 Jan 2028, valid until 11 Jan 2027, "13 Dec 2026 by Ana López" |

**Defect found in the manual run, fixed before commit:** the `Location` header was absolute and built from nginx's forwarded host, so it read `http://localhost/api/quotes/1` (port lost: a broken link). Now relative (`/api/quotes/3`), as the API contract says; the integration test now checks the exact form `/api/quotes/{id}`.

**Test fixed:** the new time-zone test used a mocked `DataSource` that returned no connection, which a real one never does; the mock now behaves like an unreachable database.

**Not in T1.2 (by design):** value ranges and the start-date window (T1.3), messages under each field (T1.4), review mark (T1.5, T1.6), quote list (T1.7). Until T1.3, out-of-range values are refused only by the database checks.
