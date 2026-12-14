# Technical Assessment — Submission

This repository is your submission. Fill in this README, the questionnaire answers, and the technical exercise, then send us the repository URL.

## Before you start

- **The repository will be public.** Do not include any confidential information, in particular nothing that belongs to your current or previous employers.
- **Do not include your CV** or personal data (phone, address, national ID). Your CV is sent to us separately.
- **AI use.** The questionnaire is solved individually and without AI tools. The technical exercise requires AI tools, working from a specification. Declare what you used in the sections below.
- You are responsible for everything you deliver. In the interview you will be asked to explain it.

## What to deliver and where

| Part | Where | Indicative time |
|------|-------|-----------------|
| Questionnaire (16 scenarios) | Answers go in `cuestionario/respuestas.md`; the scenarios are in `cuestionario/PREGUNTAS.md` | 2-3 hours |
| Technical exercise | Statement in `prueba/ENUNCIADO.md`; your specification in `prueba/especificacion/`, backend code in `prueba/src/backend/`, frontend code in `prueba/src/frontend/`, tests in `prueba/tests/` | about 4 hours |
| This README | Complete every section below | included above |
| **Total** | | **about 6-7 hours** |

Use your own pace: commit as you work. Your commit history is part of what we read.

---

## AI tools used

List every AI tool you used (name, model or version if known) and for what: specification, code, tests, questionnaire, review.

Claude

## Specification summary

Summarize your specification for the technical exercise: scope, the main requirements, and the assumptions you made.

Full specification can be consulted in [Requirements](prueba/especificacion/requirements-epics.md).

## Decisions taken

The significant decisions you made, and why.

Full specification can be consulted in [Requirements](prueba/especificacion/requirements-epics.md).

## Options discarded

What you considered and rejected, and the reason.

| Option | Why it was rejected |
|---|---|
| Microservices | The statement asks for a single project; there's no benefit at this size. |
| Layer-first packages (`controllers/`, `services/`…) | They spread one feature over many folders. |
| H2 / in-memory database | Not persistent, and a different SQL dialect, so tests wouldn't match production. |
| Document database | Constraints and multi-row transactions are harder; the policy history needs both. |
| Hibernate `ddl-auto` for the schema | Not reproducible and can't create triggers. Flyway is used; Hibernate only validates. |
| A stored, job-updated status column (Open/Expired, Active/Cancelled) | It drifts from "today". States are derived from dates when read. |
| `double` for money | Binary rounding errors. |
| `LocalDate.now()` throughout the code, or the browser's date | Agents in different zones would disagree on "today", and the date rules couldn't be
tested. |
| Ad-hoc error bodies per endpoint | NFR2 needs one format the UI can handle the same way everywhere. |
| Separate origins with CORS | More configuration and a second public URL. |
| Hexagonal / ports-and-adapters | More interfaces than value in a 4-hour scope. |
| Sign-in | Out of scope in the statement. Names are declared per action instead. |
| A demo date stored in the database, or one that can move backwards | Moving backwards would leave records dated in the future. The date is kept in
memory and resets on restart (proposal T1, to be confirmed). |

## Corrections made to AI output

Concrete cases where AI-generated output was wrong, incomplete, or contradicted your specification, what you did about it, and how you detected it.

1. **nginx waited 60 seconds when the backend was down.** Found in the Epic 0 end-to-end run: with the backend stopped, the home page hung before
showing "Not connected". I added `proxy_connect_timeout 3s`; the retest answered in 3 s.
2. **The API contract described a field the backend doesn't send** (`instance` in the error format), and had broken section cross-references. Found by
reviewing the contract against real responses. The contract was corrected.
3. **The `Location` header was absolute** (`http://localhost/api/quotes/1`), which lost the port behind nginx. Found by calling the API through nginx.
It is now relative, and the test checks it.
4. **An invalid date was reported as "malformed request"** instead of a message under the Start date field, which breaks NFR2. Found by an integration
test. The error handler now walks the exception's cause chain to find the field.
5. **A test contradicted the specification:** a 29 February start-date test went through the API, but the start-date window (T to T+60) correctly
refuses that date. I moved it to a unit test of the term rule.
6. **The connection badge showed "Checking…" for 10 seconds** before the first check. Found by a component test. It now checks right away.
7. **`prueba/.env` was not git-ignored**, so local configuration could have been committed. Found while following the documented steps to change the
review limit. A `.gitignore` was added.
8. **The demo-date button did nothing:** the form used `(ngSubmit)` without a `[formGroup]`. Found by a component test before any manual run. Fixed
with a form group.
9. **A mocked database returned null in a unit test**, causing a crash unrelated to the rule under test. The mock now throws the real exception.
10. **Scope:** the AI proposed editing files outside `prueba/`. I refused, and the content went into the specification folder instead.

## How to run the tests

How to run the backend tests, the frontend tests, and any integration tests.

How to run the backend and the frontend **together**, step by step, from a clean checkout.

Full instructions: [`prueba/README.md`](prueba/README.md).

Manual tests documented [Tests](prueba/tests/verification-log.md).

## Observations

Known limits of your solution, what you would do with more time, and anything else the reader should know.

- **What agents can do today:** create a quote and see its price straight away. Invalid details get clear messages under each field. Agents can find
any quote in a list, see which large quotes need a second agent's approval, and see when a quote has expired.
- **What is not built yet:** issuing policies, searching them, changing the insured value, cancelling, and the second-agent approval. All of them are
fully specified and ready to build in that order. They were left out to stay within the time available.
- **Business rules to confirm:** where the statement left a gap (for example whether "between" includes both ends, or how long a quote stays valid), a
decision was taken and written down with its reason. Each one is marked as pending business confirmation and can be changed in one place.
- **No sign-in:** each person types their name on each action, as the statement allows. The rule that a different agent must approve large quotes
therefore relies on people being honest until sign-in is added.
- **Showing expiry in a demo:** a "demo date" bar lets you move today's date forward to show expired quotes without waiting 30 days. It is for demos
only and goes back to the real date on restart.
- **With more time:** finish the remaining features, add sign-in and roles, and run all the checks automatically on every change.
