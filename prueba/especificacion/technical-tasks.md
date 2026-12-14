# Technical Tasks — Groomed backlog per Epic

**Sources:** `prueba/ENUNCIADO.md` (statement, read-only) and `prueba/especificacion/requirements-epics.md` (Epics, Stories, AC, Decisions D1–D29).

## Rules
- Every task traces to a story ID (or a decision / delivery item when no story exists) and to the AC it covers. `SPEC` marks specification work ENUNCIADO requires before implementation; `DEL` marks the other delivery items.
- A deliverable describes **what will exist or work when the task is done**, not how it is built.
- Estimates use Fibonacci points (1, 2, 3, 5, 8, 13). Points are relative size, not hours. Any task above 8 is split.
- Each Epic is groomed and approved before it is implemented. Each task is approved before the next one starts.
- A story is done only when all of its AC pass, with tests for its business rules.

## Legend
- **Priority:** every task is **Must** unless marked **Could**, following the PO's "Priorities and cut list" (D26).
- **⚑ flags:** the task depends on a Step 0 alignment item.

| Flag | Item |
|---|---|
| G2 | One machine-readable API error format (RFC 9457 Problem Details), defined in the API contract |
| G3 | Name of the review-limit setting and the steps to change it (D4), defined in the API contract |
| G5 | Policy-number format (D24), defined in the technical specification |
| G6 | Where the tests live and how to run them (ENUNCIADO "Delivery") |
| G7 | The root `README.md` sits outside `prueba/` and needs approval to edit |
| P1 | D11 vs R03 ("rest of the term"): to be added to the PO's business-confirmation table |
| P2 | D18 vs R04 ("premium in force"): to be added to the PO's business-confirmation table |
| P4 | The Could row points "Decline" to S6.1 AC6; the decline action is in AC1/AC4 |
| P5 | D20 "current" insured value, read as the value in force on the effective date (to confirm) |
| P6 | A policy cancelled effective on its start date shows "Cancelled, no cover" (to confirm) |
| T1 | D29: demo business date that can only move forward (proposed) |
| T3 | The review limit used is saved with each quote, so the reason text stays correct (D21) |
| T4 | D27: a term starting on 29 February ends on 28 February the next year (special case) |
| T5 | Movements, versions and reviews cannot be altered; one policy per quote, enforced in the database |
| T6 | An endorsement on the same date as a scheduled change follows timeline order (D10, D11) |

---

## Epic 0 — Application foundation
*Goal: open the app and see "connected".*

| Story ID | Task ID | Deliverable (outcome) | Points | AC covered | Notes/Flags |
|---|---|---|---|---|---|
| S0.1 | T0.1 | Backend starts locally and answers "is it running?" with success | 2 | AC1, AC2 | |
| S0.2 | T0.2 | Backend connects to the database on start-up; the status check reports the database up, or down when it can't be reached | 3 | AC1, AC2 | |
| S0.2 | T0.3 | Database choice and its reason are written down | 1 | AC3 | Feeds README |
| S0.3 | T0.4 | Agent opens the app and sees the Northgate Cover home page with Quotes and Policies placeholders | 2 | AC1, AC2 | |
| S0.4 | T0.5 | Home page shows "connected" when everything is up and "not connected" when the backend is down | 2 | AC1, AC2 | |
| S0.5 | T0.6 | One command on a clean machine starts the database, backend and frontend, and the home page shows "connected" | 5 | AC1 | Compose, healthchecks, named volume |
| S0.5 | T0.7 | Developers can run the app without containers, following written steps | 1 | AC1 | |
| S1.3 | T0.8 | Any API error already comes back in the single machine-readable format | 1 | AC3 (groundwork) | ⚑G2 |
| SPEC | T0.9 | Reviewers can open an HTML architecture page that shows the overall architecture (browser → nginx → backend → database, Compose containers), the reasoning for each choice, the technologies and versions used, and the database tables with their keys and relations | 5 | ENUNCIADO "Delivery" (scope, persistence choice); S0.2 AC3 | `prueba/especificacion/architecture.html`; feeds README "Decisions taken" |
| SPEC | T0.10 | The same page shows the scope of frontend and backend work for Epics 1–6: a diagram of the backend services and the endpoints each one serves, and a diagram of the screens to deliver with how the agent moves between them, each traced to its stories | 3 | ENUNCIADO "Delivery" (scope, contract); D26, D28 | Endpoints match `api-contract.html` ⚑G2; Must and Could items marked |
| SPEC | T0.11 | Reviewers can open an HTML API contract page with every endpoint, its payloads and errors: the single error format with its codes and field messages, the review-limit setting and the steps to change it, and the policy-number format | 3 | ENUNCIADO "Delivery" (contract); S1.3 AC3; S1.5 AC4; D4, D24 | `prueba/especificacion/api-contract.html`; resolves ⚑G2 ⚑G3 ⚑G5 |

**Epic 0 total: 28 points**

---

## Epic 1 — Quoting
*Goal: create a quote and see its price; see clear messages for invalid input; find it again in the quote list; see a large quote marked "Needs review".*

| Story ID | Task ID | Deliverable (outcome) | Points | AC covered | Notes/Flags |
|---|---|---|---|---|---|
| S1.1 | T1.1 | Every business type and insured value gets the same premium, with all four PO examples reproduced | 3 | AC1–AC4 | D7, D8 |
| S1.2 | T1.2 | Agent creates a valid quote and sees its premium, term and last valid date (C+29) | 5 | AC1, AC6–AC8 | D9, D16, D27 ⚑T4 |
| S1.2 | T1.3 | Invalid quote details are refused at every boundary in the table | 3 | AC2–AC5 | D25 |
| S1.3 | T1.4 | Every refusal shows under its field (or at the top of the form), several at once, with the agent's input kept | 5 | AC1–AC3 | ⚑G2 |
| S1.5 | T1.5 | Quotes above the review limit are saved as needing review; the limit changes through one setting and affects only new quotes | 3 | AC1–AC4 | D2, D4, D21 ⚑G3 |
| S1.6 | T1.6 | Agent sees the "Needs review" mark and its reason with the limit amount | 2 | AC1 | AC2 is verified in T2.2 ⚑T3 |
| S1.4 | T1.7 | Agent sees quotes 10 per page, newest first, with state and review status, and opens one | 5 | AC1, AC3, AC4 | D14, D28; "Issued" appears after Epic 2 |
| S1.4 | T1.8 | Agent filters the list to "Needs review" | 2 | AC2 | |
| D29 | T1.9 | A quote can be shown as Expired in the browser without waiting 30 days | 3 | D29 | ⚑T1 |

**Epic 1 total: 31 points**

---

## Epic 2 — Issuing policies
*Goal: issue a policy from a quote; see a refusal for an expired, reused or out-of-date quote.*

| Story ID | Task ID | Deliverable (outcome) | Points | AC covered | Notes/Flags |
|---|---|---|---|---|---|
| S2.1 | T2.1 | Agent issues a valid quote and gets a policy with a number, the quote's premium, version 1 and an issue movement for the full premium | 5 | AC1, AC5 | D10 ⚑G5 |
| S2.1 | T2.2 | Issue is refused for an expired quote, a past start date (told to create a new quote) or an unapproved review | 3 | AC2, AC3; S1.6 AC2 | D9, D19 |
| S2.1 | T2.3 | A quote can't be issued twice, even by two agents at the same moment; the list shows it as Issued | 3 | AC4 | ⚑T5 |
| S2.2 | T2.4 | Issuing requires name, responsibility check box and reason; who, when and why are recorded by the system | 3 | AC1, AC3–AC5 | D12, D13 |
| S2.2 | T2.5 | Recorded movements and versions can't be changed or deleted, through the app or directly | 2 | AC2 | ⚑T5 |

**Epic 2 total: 16 points**

---

## Epic 3 — Finding policies
*Goal: search for the new policy, open it, see its issue movement and premium.*

| Story ID | Task ID | Deliverable (outcome) | Points | AC covered | Notes/Flags |
|---|---|---|---|---|---|
| S3.1 | T3.1 | Agent finds a policy by exact number or part of the business name, 10 per page, newest issued first; no text lists all | 5 | AC1, AC3, AC4 | D14, D24 |
| S3.1 | T3.2 | Agent filters by Active, Cancelled or Expired, combined with the text; Expired is demonstrable | 3 | AC2 | D15, D29 ⚑T1 |
| S3.1 | T3.3 | Agent sees "No policies found" when nothing matches | 1 | AC5 | **Could** |
| S3.2 | T3.4 | Agent opens a policy and sees all versions and movements (type, effective date, recorded time, amount, who, why) | 5 | AC1, AC2 | D10, D23 |
| S3.2 | T3.5 | Agent sees the premium in force today and the status, with its cover note | 3 | AC3 | D10, D15; "cover starts" note is **Could** ⚑P6 |

**Epic 3 total: 17 points**

---

## Epic 4 — Changing the insured value
*Goal: endorse a policy, then check the new movement and premium in its history.*

| Story ID | Task ID | Deliverable (outcome) | Points | AC covered | Notes/Flags |
|---|---|---|---|---|---|
| S4.1 | T4.1 | Agent endorses an active policy and sees the new premium and the additional or return premium for the days remaining | 5 | AC5, AC6 | D5–D8 |
| S4.1 | T4.2 | An endorsement dated before a scheduled change is charged only up to that change, which stays as recorded | 5 | AC2, AC6 | D10, D11 ⚑P1 ⚑T6 |
| S4.1 | T4.3 | Endorsement is refused for a non-active policy, a date outside the term, the same value or a value out of range | 3 | AC1–AC4 | D17, D20 ⚑P5 |
| S4.1 | T4.4 | The endorsement appears in the history as a traced movement and a new version | 2 | AC7 | S2.2 |

**Epic 4 total: 15 points**

---

## Epic 5 — Cancelling policies
*Goal: cancel a policy, filter search by "Cancelled", check the refund in its history.*

| Story ID | Task ID | Deliverable (outcome) | Points | AC covered | Notes/Flags |
|---|---|---|---|---|---|
| S5.1 | T5.1 | Agent cancels an active policy and sees the refund for the days remaining (full on the start date, 1 day on the end date) | 5 | AC3, AC5 | D5–D8, D15 ⚑P6 |
| S5.1 | T5.2 | A cancellation before scheduled endorsements also returns what they charged, with the breakdown by period | 5 | AC2, AC3 | D18 ⚑P2 |
| S5.1 | T5.3 | A second cancellation, an endorsement after cancelling, or a date outside the term is refused | 2 | AC1, AC6 | |
| S5.1 | T5.4 | The cancellation appears in the history (version at 0.00) and under the "Cancelled" filter | 2 | AC4 | D10, S2.2 |

**Epic 5 total: 14 points**

---

## Epic 6 — Quote review by a second agent
*Goal: approve a "Needs review" quote as a different agent, then issue it.*

| Story ID | Task ID | Deliverable (outcome) | Points | AC covered | Notes/Flags |
|---|---|---|---|---|---|
| S6.1 | T6.1 | A second agent approves a quote that needs review; it shows "Approved" and can then be issued while still valid | 5 | AC1, AC2, AC4, AC5 | D12, D13, D22, D26 |
| S6.1 | T6.2 | A review is refused for the creator's own name, a repeat review, an expired quote or a past start date | 3 | AC1, AC3, AC7 | D16, D19 |
| S6.1 | T6.3 | An agent declines a quote; it shows "Declined" and can't be issued | 2 | AC4, AC6 | **Could** ⚑P4 |

**Epic 6 total: 10 points**

---

## Delivery — ENUNCIADO items
*Goal: everything the statement asks to deliver besides the code.*

| Story ID | Task ID | Deliverable (outcome) | Points | AC covered | Notes/Flags |
|---|---|---|---|---|---|
| DEL | T7.1 | The root README has every section completed: AI tools and corrections, decisions, discarded options, how to run, cut list | 2 | Delivery | ⚑G7 |
| DEL | T7.2 | Reviewers can find and run every test from documented steps | 1 | Delivery | ⚑G6 |

**Delivery total: 3 points**

---

## Summary

| Epic | Points |
|---|---:|
| 0 — Application foundation | 25 |
| 1 — Quoting | 31 |
| 2 — Issuing policies | 16 |
| 3 — Finding policies | 17 |
| 4 — Changing the insured value | 15 |
| 5 — Cancelling policies | 14 |
| 6 — Quote review by a second agent | 10 |
| Delivery | 3 |
| **Total** | **131** |

**Cut order if time runs short:** Could items first (T3.3, T6.3, the "cover starts" note in T3.5), then work from the bottom up in priority order. Everything cut is listed in the README.

Technical decisions and the AI-corrections log are kept in `prueba/especificacion/technical-decisions.md`.
