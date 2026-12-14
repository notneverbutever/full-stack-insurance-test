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
| T1.3 | 30 backend (integration + handler), 1 moved | Whole boundary table against the running stack on the real date | Pass | 1 found by tests, fixed before commit |
| T1.4 | 7 frontend (5 mapper, 2 form) | S1.3 "Try it" in a real browser, correct and resubmit | Pass | — (one false alarm explained) |
| T1.5 | 23 backend (unit, context, integration) | Contract §11 steps followed on the real stack; wrong value; migration on existing rows | Pass | 1 gap found (`.env` not git-ignored), fixed |
| T1.6 | 3 frontend | S1.6 "Try it" through the form in a real browser | Pass | — |
| T1.7 | 6 backend (integration), 9 frontend | Quote list used in a real browser: open, page, open a quote | Pass | — |
| T1.8 | 3 backend (integration), 6 frontend | S1.4 "Try it" in a real browser; filter count cross-checked in SQL | Pass | — |
| T1.9 | 14 backend (unit, integration), 9 frontend | Quote moved to Expired with the banner in a real browser; restart and demo clock off | Pass | 1 bug found by the tests (banner form did not submit), fixed |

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

### T1.3 — Invalid quote details are refused at every boundary (S1.2 AC2–AC5, D25)

**Automated, backend** (`./mvnw verify`: 88 tests, 0 failures). `QuoteValidationIntegrationTests` (27) on PostgreSQL with T fixed at 10 Mar 2027:

| S1.2 boundary row | Value | Expected | Result |
|---|---|---|---|
| Insured value | 9,999.99 | Refused: "Insured value must be between 10,000.00 and 2,000,000.00." | Pass |
| Insured value | 10,000.00 | Accepted | Pass |
| Insured value | 2,000,000.00 | Accepted | Pass |
| Insured value | 2,000,000.01 | Refused (same message) | Pass |
| Start date | T−1 (9 Mar 2027) | Refused: "Start date must be between 10 Mar 2027 and 9 May 2027." | Pass |
| Start date | T (10 Mar 2027) | Accepted | Pass |
| Start date | T+60 (9 May 2027) | Accepted | Pass |
| Start date | T+61 (10 May 2027) | Refused (same message) | Pass |
| Business name | empty / only spaces | Refused: "Business name is required." | Pass |
| Business name | 201 characters | Refused: "Business name must be at most 200 characters." | Pass |

Also checked: 200 characters with spaces around them accepted and saved without the spaces (D25); each of the four business types accepted, an unknown one ("FARM") refused with the allowed labels (AC4); 0 and negative values refused; more than two decimals refused; creator name empty or 201 characters refused; a value of the wrong type ("a lot", "next week") refused **under its field**; a body that is not JSON still `MALFORMED_REQUEST`; **S1.3 "Try it"**: 5,000.00 with T+61 returns both messages together; **refusal point 1**: three refused requests leave the quote count unchanged.

`ApiExceptionHandlerTests` (+2): wrong-type value becomes a field error; field labels derived from field names ("insuredValue" → "Insured value").

**Defect found by the tests, fixed before commit:** a date that is not a date came back as `MALFORMED_REQUEST` at the top instead of under its field. The handler looked at the deepest cause (Java's date-parse error), which does not know the field; it now walks the cause chain to Jackson's error, which does.

**Test moved:** the T1.2 API test with a 29 Feb 2028 start is now (correctly) refused by the start-date window, since T is fixed at 10 Mar 2027. The leap-day term stays covered by `TermTests` and a new `QuoteTests.leapDayStartEndsOn28FebruaryNextYear`.

**Manual, full stack in Compose** (real T = 13 Dec 2026, so T+60 = 11 Feb 2027):

| Input | Result |
|---|---|
| Insured value 9,999.99 / 10,000.00 / 2,000,000.00 / 2,000,000.01 | 400 / 201 (premium 150.00) / 201 (premium 9,900.00) / 400 |
| Start date 12 Dec 2026 / 13 Dec 2026 / 11 Feb 2027 / 12 Feb 2027 | 400 / 201 / 201 / 400; message "Start date must be between 13 Dec 2026 and 11 Feb 2027." |
| Business name "   " / 201 characters | 400 required / 400 at most 200 |
| Business type "FARM" | 400 "Business type must be one of: Office, Retail shop, Restaurant, Workshop." |
| Start date "tomorrow" | 400 "Start date must be a valid date." under `startDate` |
| Insured value 250,000.005 | 400 "Insured value must have at most two decimals." |
| S1.3 "Try it": 5,000.00 + T+61 | 400 with both field errors |

**Not in T1.3 (by design):** the form still shows only the top message ("Some details are not valid."); messages under each field, several at once with input kept, arrive with T1.4.

### T1.4 — Every refusal shows under its field or at the top, several at once, input kept (S1.3 AC1–AC3)

One shared error mapper (`shared/problem.ts`, A11) and one form helper (`shared/form-errors.ts`) that later forms reuse.

**Automated, frontend** (`ng test`: 27 tests, 0 failures):

| Check (refusal point) | Test | Result |
|---|---|---|
| Field errors go under their control, several at once (3; AC2) | `problem.spec.ts` | Pass |
| Two messages for the same field are both kept | `problem.spec.ts` | Pass |
| Errors with no field, or for a field the form does not have, go to the top (3) | `problem.spec.ts` | Pass |
| A business refusal (409) shows its detail at the top (AC1) | `problem.spec.ts` | Pass |
| Unreachable backend (status 0, or 504 with an HTML body) → "cannot be reached" | `problem.spec.ts` | Pass |
| **S1.3 "Try it"** on the form: both messages under `insuredValue` and `startDate`, fields marked `aria-invalid`, nothing repeated at the top, all typed values kept (2, 3, 4) | `quote-new.spec.ts` | Pass |
| Editing a field removes only that field's message | `quote-new.spec.ts` | Pass |
| Top-of-form refusal keeps typed values and re-enables the button (from T1.2) | `quote-new.spec.ts` | Pass |

**Manual, real browser** (headless Chrome driven via the DevTools protocol, full stack in Compose):

| Step | Result |
|---|---|
| Fill Workshop, insured value 5,000.00, start date T+61, submit | Stayed on `/quotes/new`; under Insured value: "Insured value must be between 10,000.00 and 2,000,000.00."; under Start date: "Start date must be between 14 Dec 2026 and 12 Feb 2027."; both fields outlined red (`aria-invalid`); no top message; every typed value still in the form (screenshot checked) |
| Change insured value to 50,000.00 | Its message disappeared; the start-date message stayed |
| Change start date to 15 Jan 2027 and submit | Quote created, page moved to `/quotes/10` |

**False alarm, not a defect:** the first browser run used 12 Feb 2027 as "T+61" and only one message appeared. The run was just after midnight UTC, so the business date (UTC by default, `NORTHGATE_TIME_ZONE`) had moved to 14 Dec 2026 and 12 Feb 2027 was exactly T+60, which is allowed. Rerun with T+61 taken from `GET /api/status` (13 Feb 2027): both messages shown. The browser script now reads T from the backend.

### T1.5 — Quotes above the review limit need review; the limit is one setting and affects only new quotes (S1.5 AC1–AC4, D2, D4, D21, flags G3, T3)

**Automated, backend** (`./mvnw verify`: 111 tests, 0 failures):

| Check | Test | Result |
|---|---|---|
| S1.5 boundary: 500,000.00 → no review; 500,000.01 → review (AC1, AC2) | `ReviewRuleTests` (6 cases incl. a 750,000.00 limit) | Pass |
| Reason names the limit the quote was decided with (T3) | `ReviewRuleTests.reasonNamesTheLimitItWasDecidedWith` | Pass |
| AC4: the rule uses the configured limit | `ReviewPropertiesTests.theRuleUsesTheConfiguredLimit` | Pass |
| Limits 10,000.00, 2,000,000.00 and `500000` accepted | `ReviewPropertiesTests` | Pass |
| Limits 9,999.99, 2,000,000.01, 500,000.001, −1, or none, **stop the start-up** with a message naming `NORTHGATE_REVIEW_LIMIT` | `ReviewPropertiesTests` | Pass |
| Decision and limit saved at creation | `QuoteTests.reviewDecisionAndLimitAreSavedAtCreation` | Pass |
| API, default limit: 500,000.00 → `NOT_REQUIRED`, no reason; 500,000.01 → `NEEDS_REVIEW` with reason; saved decision shown when reopened; status reports `reviewLimit` | `QuoteReviewIntegrationTests` (4) | Pass |
| **AC3 / D21**, limit set to 750,000.00: new 600,000.00 quote → `NOT_REQUIRED`; 750,000.01 → `NEEDS_REVIEW` "above 750,000.00"; a quote saved under 500,000.00 still `NEEDS_REVIEW` "above 500,000.00" | `QuoteReviewLimitChangeIntegrationTests` (2) | Pass |
| Status endpoint and service include `reviewLimit` | `StatusControllerTests`, `StatusServiceTests` (updated) | Pass |

**Manual, full stack in Compose**, following the API contract §11 steps literally:

| Step | Result |
|---|---|
| Migration V2 on a database with 10 quotes from earlier manual runs | Applied; the 5 quotes above 500,000.00 marked `needs_review = true`, all with limit 500,000.00 |
| Default: `GET /api/status`; create a Workshop 600,000.00 quote | `"reviewLimit":"500000.00"`; quote `NEEDS_REVIEW` with reason "Insured value above 500,000.00 — …" |
| Step 2: `NORTHGATE_REVIEW_LIMIT=750000.00` in `prueba/.env`; step 3: `docker compose up -d backend` | Backend healthy again |
| Step 4: `GET /api/status` | `"reviewLimit":"750000.00"` |
| Step 5: open the earlier quote | Still `NEEDS_REVIEW`, limit 500,000.00, same reason |
| Step 5: new Workshop 600,000.00 quote | `NOT_REQUIRED`, limit 750,000.00 |
| Wrong value `NORTHGATE_REVIEW_LIMIT=5` | Backend did not start: "APPLICATION FAILED TO START … Property: northgate.reviewLimit … Reason: NORTHGATE_REVIEW_LIMIT must be an amount from 10,000.00 to 2,000,000.00 with at most two decimals" |
| `.env` removed, backend restarted | Healthy, `"reviewLimit":"500000.00"` |

**Gap found and fixed:** the steps tell the team to create `prueba/.env`, but git did not ignore it, so a local value could be committed by mistake. Added `prueba/.gitignore` with `.env`.

**Not in T1.5 (by design):** the "Needs review" mark and reason on screen (T1.6); blocking the issue (T2.2); approval (Epic 6).

### T1.6 — Agent sees the "Needs review" mark and its reason with the limit amount (S1.6 AC1)

**Automated, frontend** (`ng test`: 30 tests, 0 failures):

| Check | Test | Result |
|---|---|---|
| A quote that needs review shows the mark "Needs review" and the reason "Insured value above 500,000.00 — must be approved by an agent other than its creator" | `quote-detail.spec.ts` | Pass |
| At exactly 500,000.00: mark "No review needed", no reason box | `quote-detail.spec.ts` | Pass |
| The saved reason is shown as the API gives it, so a quote decided under another limit (750,000.00) keeps its own amount (D21, T3) | `quote-detail.spec.ts` | Pass |

**Manual, real browser** (S1.6 "Try it", quotes created through the New quote form on the running stack):

| Quote | Result |
|---|---|
| Workshop 600,000.00 | Opened `/quotes/13`: marks "Open" and "Needs review"; reason box "Needs review: Insured value above 500,000.00 — must be approved by an agent other than its creator" (screenshot checked) |
| Retail shop 500,000.00 | Opened `/quotes/14`: mark "No review needed", no reason box |

**Not in T1.6 (by design):** S1.6 AC2 (a quote that needs review cannot be issued) is verified with issuing in T2.2.

### T1.7 — Agent sees quotes 10 per page, newest first, with state and review status, and opens one (S1.4 AC1, AC3, AC4; D14, D28)

**Automated, backend** (`./mvnw verify`: 117 tests, 0 failures). `QuoteListIntegrationTests` (6) on PostgreSQL, table emptied before each test, today fixed at 10 Mar 2027:

| Check | Result |
|---|---|
| 23 quotes: page 0 has 10, newest first (Business 23 … 14); `totalItems` 23, `totalPages` 3; page 2 has Business 3, 2, 1; page 3 is empty, not an error (AC3) | Pass |
| Order follows creation time, not insertion order | Pass |
| Each row: name, type, created on, last valid date, premium, review status, state (AC1); created C−30 → `EXPIRED`, C−29 → `OPEN` (D9) | Pass |
| No quotes → empty page, 200 | Pass |
| A row's id opens the quote (AC4) | Pass |
| `page=-1` → 400 under `page` "Page must be 0 or more."; `page=abc` → 400 under `page` "Page must be a number." | Pass |

**Automated, frontend** (`ng test`: 38 tests, 0 failures; `quote-list.spec.ts` 8, `quote.service.spec.ts` +1):

| Check | Result |
|---|---|
| Columns Business, Created, Valid until, Annual premium, Review, State; each row's values and labels (Needs review / No review needed, Open / Expired) | Pass |
| Business name links to `/quotes/{id}` (AC4) | Pass |
| First page by default; `?page=3` in the address asks the API for page 2 (one-based for people, zero-based for the API) | Pass |
| Previous/Next offered only where there is a page to go to | Pass |
| A page that is not a positive number is treated as page 1 | Pass |
| No quotes → "No quotes yet." with a link to create one; list cannot load → message | Pass |
| `GET /api/quotes?page=2` | Pass |

**Manual, real browser** (running stack, 14 quotes from earlier manual runs):

| Step | Result |
|---|---|
| `GET /api/quotes?page=0` | `page` 0, `size` 10, `totalItems` 14, `totalPages` 2; ids 14, 13, 12, 11… |
| Home → **Quotes** in the top bar | `/quotes`: 10 rows, newest first, marks shown (screenshot checked); "Page 1 of 2 · 14 quotes" |
| **Next →** | `/quotes?page=2`: 4 rows; "Page 2 of 2" |
| Click a business name | Opened `/quotes/4` with its premium |

**Not in T1.7 (by design):** the "Needs review" filter (T1.8, AC2); Issue and Review actions from the quote (Epics 2 and 6); "Issued" state appears once issuing exists.

### T1.8 — Agent filters the list to "Needs review" (S1.4 AC2)

The filter keeps quotes that need review, are still valid (D9) and start today or later (D19). "Not reviewed yet" is added with the review itself in Epic 6 (no review can exist before then).

**Automated, backend** (`./mvnw verify`: 120 tests, 0 failures), `QuoteListIntegrationTests` +3, today fixed at 10 Mar 2027:

| Quote | Expected | Result |
|---|---|---|
| 600,000.00, created T, starts T+5 | In | Pass |
| 500,000.00 (at the limit, no review) | Out | Pass |
| 600,000.00, created T−30 (expired today) | Out | Pass |
| 600,000.00, created T−29 (last valid day is today) | In | Pass |
| 600,000.00, start date T−1 (passed, D19) | Out | Pass |
| 600,000.00, start date T | In | Pass |
| Result: 3 quotes, newest first, all `NEEDS_REVIEW` and `OPEN`; `filter=all` and no filter both give 6 | | Pass |
| 12 quotes, 6 needing review → filter returns 6, newest first, one page | | Pass |
| `filter=expired` → 400 under `filter`: "Filter must be one of: all, needs-review." | | Pass |

**Automated, frontend** (`ng test`: 44 tests, 0 failures; `quote-list.spec.ts` +5, `quote.service.spec.ts` +1):

| Check | Result |
|---|---|
| "All quotes" (selected by default) and "Needs review" offered, with their addresses | Pass |
| `?filter=needs-review` asks the API for that filter; "Needs review" marked active and `aria-current` | Pass |
| Filter combined with the page (`?page=2&filter=needs-review` → API page 1, needs-review) | Pass |
| Unknown filter in the address → all quotes | Pass |
| Nothing waiting → "No quotes are waiting for review." | Pass |
| `GET /api/quotes?filter=needs-review&page=0` | Pass |

**Manual, real browser** (S1.4 "Try it", running stack, today 14 Dec 2026):

| Step | Result |
|---|---|
| Create "Try Big Ltd" (600,000.00) and "Try Small Ltd" (100,000.00) | `NEEDS_REVIEW` / `NOT_REQUIRED` |
| Quotes → All quotes | Both at the top of the list, 16 quotes in total |
| Click **Needs review** | `/quotes?filter=needs-review`: 7 quotes, all "Needs review"; "Try Big Ltd" shown, "Try Small Ltd" not (screenshot checked) |
| Click **All quotes** | Back to `/quotes`, full list |
| Cross-check in SQL | 8 quotes need review; 7 meet the filter. The one left out (quote 7) starts 13 Dec 2026, which had passed: excluded by D19, as intended |

### T1.9 — A quote can be shown as Expired in the browser without waiting 30 days (D29, proposal T1)

The business clock can be moved forward by whole days when `NORTHGATE_DEMO_CLOCK=true` (default `false`, `true` in Compose). Every rule reads the same clock, so dates, validity and new quotes all follow (OS6).

**Automated, backend** (`./mvnw verify`: 134 tests, 0 failures):

| Check | Test | Result |
|---|---|---|
| Moves today and the recording time forward by whole days; moves again from the moved date; never back or to the same day; clearing returns to the real date | `BusinessClockTests` (4) | Pass |
| Moving changes today for everyone; demo clock off → 409 `DEMO_CLOCK_DISABLED` even with no date (409 before 400); today or earlier → "Demo date must be after 10 Mar 2027." under `today`; no date → "Demo date is required." | `StatusServiceTests` (+4) | Pass |
| Status says `demoClockEnabled: false` by default; `PUT` refused with 409 problem+json | `StatusIntegrationTests` (+1) | Pass |
| With the demo clock on, on PostgreSQL: status says `true`; a quote created 10 Mar 2027 (last valid 8 Apr) is Open when moved to 8 Apr and Expired, in detail and list, when moved to 9 Apr; after moving, the start-date window and new quotes use the moved date; today/earlier, missing and malformed dates refused under `today` | `DemoDateIntegrationTests` (5) | Pass |

**Automated, frontend** (`ng test`: 53 tests, 0 failures; `demo-date-banner.spec.ts` 7, `status.service.spec.ts` +2):

| Check | Result |
|---|---|
| Banner shows "business date is 10 Mar 2027"; the date picker starts at the next day | Pass |
| No banner when the demo clock is off or the status cannot be read | Pass |
| Moving sends the date and reloads the page so every screen uses it | Pass |
| A refusal is shown next to the date (`aria-invalid`), no reload; an empty date is caught before calling the API | Pass |
| Day after across month, leap-year and year ends | Pass |
| `GET /api/status`, `PUT /api/demo/today` | Pass |

**Bug found by the tests:** the banner's form used `(ngSubmit)` without a `[formGroup]`, so the button did nothing. Fixed with a form group.

**Manual, real browser** (running stack, real date 14 Dec 2026; quote 16 last valid on 12 Jan 2027):

| Step | Result |
|---|---|
| Open `/quotes/16` | Banner "Demo date: business date is 14 Dec 2026"; quote "Open" |
| Move to 1 Dec 2026 | Refused next to the date: "Demo date must be after 14 Dec 2026."; date unchanged |
| Move to 12 Jan 2027 (last valid day) | Page reloads: banner 12 Jan 2027; quote still "Open" |
| Move to 13 Jan 2027 | Banner 13 Jan 2027; quote "Expired" (screenshot checked); Quotes list shows only "Expired" |
| Restart the backend | `today` back to 14 Dec 2026 (memory only, as proposed in T1) |
| `NORTHGATE_DEMO_CLOCK=false` | Status `demoClockEnabled: false`; `PUT /api/demo/today` → 409 `DEMO_CLOCK_DISABLED` with its message |

**Not in T1.9 (by design):** an expired quote cannot be issued (S2.1, Epic 2); expired policies and the Expired filter (Epic 3, T3.2) use the same banner. Proposal T1 (memory only, reset on restart) is still to be confirmed.

### Epic 1 end-to-end run

Run after T1.9 on a fresh data volume (`docker compose down -v`, then `docker compose up --build -d --wait`), business date T = 14 Dec 2026. All three containers healthy.

**Test suites:** backend `./mvnw verify` 134 tests, 0 failures; frontend `ng test` 53 tests, 0 failures; `ng build` clean.

**S1.2 boundaries, through the API on the real date:**

| Input | Value | Result |
|---|---|---|
| Insured value | 9,999.99 / 2,000,000.01 | 400 "Insured value must be between 10,000.00 and 2,000,000.00." |
| Insured value | 10,000.00 / 2,000,000.00 | 201 (premium 150.00 / 2,640.00) |
| Start date | T−1 / T+61 | 400 "Start date must be between 14 Dec 2026 and 12 Feb 2027." |
| Start date | T / T+60 | 201 |
| Business name | only spaces / 201 characters | 400 "Business name is required." / "…at most 200 characters." |
| Business type | FARM | 400 "Business type must be one of: Office, Retail shop, Restaurant, Workshop." |
| Insured value (S1.5 review limit) | 500,000.00 / 500,000.01 | 201 No review needed / 201 Needs review |

**Every story through the browser:**

| Story | Step | Result |
|---|---|---|
| S1.3 | "Try it": 5,000.00 and T+61 together | Both messages at once, each under its field; business name kept |
| S1.1, S1.2 | The four PO examples through the New quote form | €150.00, €1,050.00, €2,970.00, €676.30, all as expected; valid until 12 Jan 2027 (C+29) |
| S1.5, S1.6 | 600,000.00 and 512,345.67 | "Needs review" with "Insured value above 500,000.00 — must be approved by an agent other than its creator"; 100,000.00 and 500,000.00 show "No review needed" and no reason |
| S1.4 | Quotes (13 in total) | 10 rows, newest first; "Page 1 of 2 · 13 quotes"; Next → 3 rows on page 2; a name opens its quote |
| S1.4 | "Try it": Needs review filter | 4 quotes, all "Needs review" (the 4 above the limit) |
| D29 | Banner: move to C+30 (13 Jan 2027) | Every quote "Expired" (screenshot checked); Needs review filter now "No quotes are waiting for review." |
| D29 | Restart the backend | Back to 14 Dec 2026, quotes "Open" again |

S1.5 AC3–AC4 (changing the limit affects only new quotes) were run on the real stack in T1.5 and not repeated here.

**No defects found.** The first attempt of the run script clicked the demo banner's button instead of the form's (both are submit buttons); the script was corrected to click the form's button and the whole run repeated on a fresh volume. The app was not changed.
