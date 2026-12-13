# Requirements — Epics, Stories and Acceptance Criteria

**Source of truth:** `prueba/ENUNCIADO.md`. Every story names the requirement it comes from.

Two kinds of content appear here:
- **From the statement:** rules taken directly from `ENUNCIADO.md`.
- **Decisions taken (D1–D29):** where the statement leaves a gap or a choice to the team, the team's decision is written down with its reasoning. Some decisions add rules the statement does not contain (for example the second-agent review, the responsibility check box and the required Reason). Each of these is marked as a decision and can be traced to its reason.

This document is the product view. Technical definitions (the frontend–backend contract, error format, data protection mechanisms) are not covered here and belong to the technical specification.

## Context

Northgate Cover's agents price and change small-business policies in spreadsheets, and the numbers often disagree between agents. This backlog describes what agents need in order to quote, issue, find, change and cancel policies in one shared tool.

**Users:** Northgate agents, in a single role, as the statement allows. Agents create quotes, issue policies, endorse, cancel and search. An agent also reviews quotes created by another agent (R07; D1). Sign-in is out of scope, so each person declares their name on each form (D3, D12).

**Glossary (from the statement):** Policy, Quote, Insured value, Endorsement, Premium movement, Term.

**Glossary (used in this document):**
- **Version:** the policy as it stands after each premium movement (D10).
- **Status:** Active, Cancelled or Expired (D15).
- **Review:** approval or decline of a quote by an agent other than its creator (D1, D16).
- **Review limit:** the insured value above which a quote needs review; currently 500,000.00 (D2, D4).

## How refusals are described (applies to every story)

A **clear message** (NFR2) means all of the following, so it can be checked:
1. The action is not carried out and nothing is saved.
2. The message names the rule that was broken, using the values involved (e.g. "Insured value must be between 10,000.00 and 2,000,000.00").
3. If the problem is in one field, the message is shown under that field. Otherwise it is shown at the top of the form.
4. The values the person entered stay in the form.
5. Every screen follows points 1–4 in the same way.

In boundary cases below, **T** is today's date and **C** is the quote's creation date.

## Delivery order

The epics are ordered so that each one adds something an agent can try in the browser, building on the epics before it. Search and policy history come right after issuing, so that every later change (endorsement, cancellation) can be checked from the screen. The two cross-cutting rules start as soon as they are first needed: clear messages (NFR2) with the first form, and traceability (NFR1) with the first premium movement. Every later epic must also meet them.

| # | Epic | Source | What an agent can try in the browser when it is done |
|---|------|--------|------------------------------------------------------|
| 0 | Application foundation | Goal | Open the app and see "connected" |
| 1 | Quoting | R01, Rating rules, NFR2, R07 (rule and mark) | Create a quote and see its price; see clear messages for invalid input; find it again in the quote list; see a large quote marked "Needs review" |
| 2 | Issuing policies | R02, NFR1 | Issue a policy from a quote; see a refusal for an expired, reused or out-of-date quote |
| 3 | Finding policies | R06, R05 | Search for the new policy, open it, see its issue movement and premium |
| 4 | Changing the insured value | R03 | Endorse a policy, then check the new movement and premium in its history |
| 5 | Cancelling policies | R04 | Cancel a policy, filter search by "cancelled", check the refund in its history |
| 6 | Quote review by a second agent | R07 (review) | Approve a "Needs review" quote as a different agent, then issue it |

**Testing expired cases (D29):** expired quotes (R02) and expired policies (R06) must be demonstrable in the browser without waiting 30 days or a year. How this is done is left to the technical specification.

---

## EPIC 0 — Application foundation (barebone app running end to end)

*Source: Goal.*
*Why: every other epic is built on a running backend, frontend and database. This epic delivers a barebone app that opens in the browser and is connected end to end, with no business features yet.*

### S0.1 Initialize the backend
As the team, we want an empty backend (Java, Spring Boot, as the statement requires) that starts and answers requests, so that features can be added to it.
- **AC1:** The backend starts locally without errors.
- **AC2:** It answers a basic "is it running?" request with a success response.

### S0.2 Initialize the database
As the team, we want a database connected to the backend, so that quotes and policies can be saved later.
- **AC1:** The database starts together with the backend, and the backend connects to it on start-up.
- **AC2:** The "is it running?" check also confirms that the database can be reached.
- **AC3:** The choice of database and the reason for it are written down (the statement asks for this).

### S0.3 Initialize the frontend
As an agent, I want to open the application in my browser, so that I know it is there for me to use.
- **AC1:** The frontend (Angular, as the statement requires) starts locally and opens in the browser.
- **AC2:** It shows an empty home page with the Northgate Cover name and placeholders for the future sections (Quotes, Policies).

### S0.4 Connect the frontend to the backend
As an agent, I want the page to show that it is talking to the real system, so that I know it is not a mock-up.
- **AC1:** The home page asks the backend for its status and shows "connected" when the backend and database are up.
- **AC2:** If the backend is down, the page shows "not connected" instead of failing silently.

### S0.5 Start everything from scratch
As the team, we want written steps to start the backend, database and frontend together from a clean copy, so that anyone can see the barebone app working.
- **AC1:** Following the written steps on a clean machine, the home page opens in the browser and shows "connected".

---

## EPIC 1 — Quoting

*Source: R01, Rating rules, NFR2, R07 (rule and mark).*

### S1.1 Price a policy the same way every time
*Source: Rating rules.*
As an agent, I want the premium calculated by fixed rules, so that every agent gets the same price for the same business.
- **AC1:** Annual premium = insured value ÷ 1,000 × the rate for the business type:

  | Business type | Rate per 1,000 |
  |---------------|---------------:|
  | Office | 1.20 |
  | Retail shop | 2.10 |
  | Restaurant | 3.40 |
  | Workshop | 4.50 |

- **AC2:** If the insured value is above 500,000.00, a 10% large-value loading is added. At exactly 500,000.00 it is not added.
- **AC3:** The annual premium is never lower than 150.00.
- **AC4:** All amounts are in euros with two decimals, rounded as in D7 and D8.
- **Examples:**

  | Business type | Insured value | Annual premium | Why |
  |---|---:|---:|---|
  | Office | 100,000.00 | 150.00 | 120.00 is below the minimum |
  | Retail shop | 500,000.00 | 1,050.00 | No loading at exactly 500,000 |
  | Workshop | 600,000.00 | 2,970.00 | 2,700.00 + 10% |
  | Office | 512,345.67 | 676.30 | Rounded once at the end (D8) |

### S1.2 Create a quote
*Source: R01.*
As an agent, I want to create a quote from a business name, a business type, an insured value and a start date, so that I can offer a price.
- **AC1:** Given valid details, when the agent creates the quote, then it is saved and shows its annual premium (S1.1), its term, and its last valid date.
- **AC2:** The insured value must be between 10,000.00 and 2,000,000.00, both included. **Interpretation:** the statement's "between" is read as including both ends; the business must confirm.
- **AC3:** The start date must be between T and T+60, both included.
- **AC4:** The business type must be one of: Office, Retail shop, Restaurant, Workshop.
- **AC5:** The business name is required and is at most 200 characters, ignoring spaces at the start and end (D25).
- **AC6:** The form asks for the name of the person creating the quote. It is required and recorded with the quote. This is an addition to R01's four fields (D16).
- **AC7:** The quote shows its last valid date: C+29 (D9).
- **AC8:** The quote shows its term: from the start date to the day before the same date one year later (e.g. 15 March 2027 → 14 March 2028). A start date of 29 February ends on 28 February the next year (D27).
- **Boundary cases:**

  | Input | Value | Result |
  |---|---|---|
  | Insured value | 9,999.99 | Refused |
  | Insured value | 10,000.00 | Accepted |
  | Insured value | 2,000,000.00 | Accepted |
  | Insured value | 2,000,000.01 | Refused |
  | Start date | T−1 | Refused |
  | Start date | T | Accepted |
  | Start date | T+60 | Accepted |
  | Start date | T+61 | Refused |
  | Business name | empty or only spaces | Refused |
  | Business name | 201 characters | Refused |

### S1.3 Clear messages when something is not allowed
*Source: NFR2.*
As an agent, I want a clear message whenever my input is invalid or a business rule stops my action, so that I know what to fix.
- **AC1:** Every refusal in every epic meets the five points in "How refusals are described".
- **AC2:** When several fields are wrong at once, each one shows its own message at the same time.
- **AC3:** Every refusal is also returned by the system in one consistent, machine-readable format (NFR2). The format is defined in the technical specification.
- **Try it:** enter an insured value of 5,000.00 and a start date T+61 together, and see both messages, each under its field.

### S1.4 Quote list
*Source: R02, R07 (D28).*
As an agent, I want to see the existing quotes, so that I can issue a quote after the day it was created, or review a quote created by another agent.
- **AC1:** The list shows each quote's business name, creation date, last valid date (D9), annual premium, review status (No review needed, Needs review, Approved, Declined) and its state. The state is **Issued** if a policy was created from it (this never changes, even after C+29); otherwise **Expired** from C+30 (D9); otherwise **Open**. The review status is shown separately: a Declined quote can show as Open until it expires, but no Issue action is offered.
- **AC2:** The agent can filter to "Needs review": quotes that need review, have not been reviewed yet, are still valid, and whose start date is T or later.
- **AC3:** Results are shown 10 per page (D14), newest created first.
- **AC4:** The agent can open a quote from the list and, if allowed, issue it (S2.1) or review it (S6.1).
- **Try it:** create two quotes, see both in the list, then filter by "Needs review" and see only the one above the review limit (currently 500,000.00).

### S1.5 Apply the review rule
*Source: R07.*
As the Product Owner, I want large quotes to be checked by a second agent, so that no single person can turn a large risk into a policy alone.
- **AC1:** A quote with an insured value above the review limit (currently 500,000.00, D2) needs review.
- **AC2:** A quote at or below the limit does not need review.
- **AC3:** Whether a quote needs review is decided when the quote is created and saved with it. Changing the limit later affects only new quotes (D21).
- **AC4:** The limit is kept in one system setting and can be changed without changing how the rule works. The technical specification names the setting and how to change it (D4).
- **Boundary cases (at the current limit):** 500,000.00 → no review. 500,000.01 → review.

### S1.6 Show the agent when a quote needs review
*Source: R07.*
As an agent, I want to see when a quote needs review and why, so that I know it cannot be issued yet.
- **AC1:** A quote that needs review is marked "Needs review", with the reason "Insured value above [review limit] — must be approved by an agent other than its creator" (e.g. "Insured value above 500,000.00 — …" at the current limit).
- **AC2:** A quote that needs review cannot be issued until it is approved (approval arrives in Epic 6, S6.1).
- **Try it:** create a quote for 600,000.00 and see the mark and the reason.

---

## EPIC 2 — Issuing policies

*Source: R02, NFR1.*

### S2.1 Issue a policy from a quote
*Source: R02.*
As an agent, I want to turn a valid quote into a policy, so that the business is covered.
- **AC1:** Given a quote within its validity (D9), whose start date is T or later (D19), that has not been issued, and that does not need review (S1.5) or has been approved (S6.1), when the agent issues it, then a policy is created with a policy number and the quote's annual premium.
- **AC2:** An expired quote cannot be issued.
- **AC3:** A quote whose start date is before T cannot be issued. The message tells the agent to create a new quote (D19).
- **AC4:** A quote can become at most one policy. A second attempt, including two attempts at the same moment, is refused.
- **AC5:** The issue is recorded as a premium movement and creates version 1 of the policy (D10). The issue movement's amount is the full annual premium of the quote (R02: the term always runs the full 12 months from the start date, so nothing is pro-rated).
- **Boundary cases:**

  | Issued on | Quote start date | Result |
  |---|---|---|
  | C+29 | T or later | Accepted |
  | C+30 | any | Refused: quote expired |
  | any day within validity | T−1 | Refused: start date has passed |

### S2.2 Every premium movement can be traced
*Source: NFR1.*
As an agent, I want to know who made each premium movement, when, and why, so that changes can be checked later.
- **AC1:** Every premium movement (issue, endorsement, cancellation) records who made it, when, and why.
- **AC2:** Past movements can never be changed or deleted. No screen offers to edit or delete them.
- **AC3:** The issue, endorsement and cancellation forms ask for the agent's name and the responsibility check box. Without both the action is refused (D12).
- **AC4:** The date and time of each movement are set by the system, not typed by the person.
- **AC5:** The issue, endorsement and cancellation forms have a required "Reason" text. If it is empty or only spaces, the action is refused (D13).

---

## EPIC 3 — Finding policies

*Source: R06, R05.*

### S3.1 Search policies
*Source: R06.*
As an agent, I want to search and filter policies, so that I can find one without going through the whole list.
- **AC1:** The agent types into one search box. It returns policies whose number matches the text exactly, **or** whose business name contains the text, ignoring upper/lower case in both (D24).
- **AC2:** The agent can filter by status: Active, Cancelled, Expired (D15). The filter can be combined with the search text.
- **AC3:** Results are shown in pages of 10 (D14), newest issued first (D24).
- **AC4:** With no search text and no filter, all policies are listed.
- **AC5:** When nothing matches, the agent sees "No policies found".
- **Try it:** issue a policy (Epic 2), then find it by its number and by part of its business name.

### S3.2 See a policy's history
*Source: R05.*
As an agent, I want to open a policy and see everything that happened to it, so that I can answer the customer's questions.
- **AC1:** The agent sees the policy's versions (D10).
- **AC2:** The agent sees each premium movement with its type, its effective date, the date and time it was recorded, its amount, who made it and why (D23).
- **AC3:** The agent sees the premium currently in force (D10) and the current status (D15).
- **Try it:** open the policy from the search results and see its issue movement and its premium.

---

## EPIC 4 — Changing the insured value

*Source: R03.*

### S4.1 Endorse the insured value
As an agent, I want to change the insured value of an active policy, so that the cover matches the business's needs.
- **AC1:** Only an Active policy can be endorsed (D15). A Cancelled or Expired policy is refused.
- **AC2:** The effective date must be T or later and within the term. It may fall before a change that is already scheduled for a later date (D11).
- **AC3:** The new insured value must be between 10,000.00 and 2,000,000.00 and different from the current one (D20).
- **AC4:** Endorsements are not reviewed: any new insured value within the range is accepted, including values above the review limit (R07 covers quotes only; known limitation, D17).
- **AC5:** The new annual premium is calculated with the same rules (S1.1). The new insured value applies from the effective date, included (D6).
- **AC6:** The additional premium, or the return premium if the price goes down, is in proportion to the days it covers: up to the next scheduled change, or to the term end (D5–D8, D11; see Resulting formulas).
- **AC7:** It is recorded as a premium movement (S2.2) and creates a new version (D10).
- **Boundary cases:**

  | Situation | Result |
  |---|---|
  | Effective date T−1 | Refused |
  | Policy not started yet, effective date after T but before the start date | Refused (outside the term) |
  | Effective date = term end date | Accepted (1 day remaining) |
  | Effective date = term end date + 1 | Refused |
  | Effective date before a change already scheduled for a later date | Accepted: the new value applies until the scheduled change, which stays as recorded (D11) |
  | New insured value = current value | Refused |
  | Office, current 50,000.00 → new 100,000.00 (both premiums 150.00) | Accepted: new version, movement 0.00 |
  | New insured value 9,999.99 or 2,000,000.01 | Refused |
  | Current 400,000.00 → new 2,000,000.00 | Accepted, no review (D17) |

- **Try it:** endorse a policy, then open its history (S3.2) and see the new version, the movement and the new premium in force.

---

## EPIC 5 — Cancelling policies

*Source: R04.*

### S5.1 Cancel a policy
As an agent, I want to cancel an active policy, so that the business stops being covered and gets back the unused premium.
- **AC1:** Only an Active policy can be cancelled (D15). A policy can be cancelled only once.
- **AC2:** The effective date must be T or later and within the term. It may fall before a change that is already scheduled for a later date (D18).
- **AC3:** The refund returns exactly what was charged for the days from the effective date to the term end, including any endorsement scheduled after the effective date, which will never take effect (D5–D8, D18; see Resulting formulas). With no scheduled change, this is the premium in force × days remaining ÷ days in term.
- **AC4:** It is recorded as a premium movement (S2.2) and creates a new version (D10).
- **AC5:** From the moment the cancellation is recorded, the policy's status is Cancelled. The cover and the premium in force continue up to and including the day before the effective date (D6, D15). Until then the status is shown as "Cancelled, cover ends [that day]".
- **AC6:** A Cancelled policy cannot be endorsed or cancelled again.
- **Boundary cases:**

  | Situation | Result |
  |---|---|
  | Policy not started yet, effective date after T but before the start date | Refused (outside the term) |
  | Effective date = start date | Full annual premium refunded |
  | Effective date = term end date | Refund for 1 day |
  | Effective date before an endorsement already scheduled for a later date | Accepted: the refund also returns what the scheduled endorsement charged, since it never takes effect (D18) |
  | Second cancellation | Refused |

- **Try it:** cancel a policy, find it with the "Cancelled" filter (S3.1), check the refund in its history, and try to endorse it.

---

## EPIC 6 — Quote review by a second agent

*Source: R07. Reviewer and review: D1, D3, D12, D16, D22, D26.*

*The review rule and the "Needs review" mark are delivered earlier, in Epic 1 (S1.5, S1.6). This epic adds the review itself.*

### S6.1 A second agent reviews the quote
As an agent, I want to approve or decline a quote created by another agent, so that only checked risks become policies.
- **AC1:** An agent can approve or decline a quote that needs review, is still valid, and whose start date is T or later. A quote whose start date has passed cannot be reviewed; the message tells the agent to create a new quote (D19).
- **AC2:** The review form asks for the reviewer's name, the responsibility check box (D12) and a reason. The review records these, the date and time, and the decision.
- **AC3:** The reviewer's name must be different from the name of the person who created the quote. Otherwise the review is refused with "A quote cannot be approved by the person who created it" (D16).
- **AC4:** After the review, the quote's mark changes from "Needs review" to "Approved" or "Declined".
- **AC5:** An approved quote can be issued while it is still valid. Approval does not extend the validity (D22).
- **AC6:** A declined quote cannot be issued.
- **AC7:** A review, once recorded, cannot be changed or repeated.
- **Try it:** create a quote for 600,000.00, see the mark and the reason, try to issue it, try to approve it with the creator's name, approve it with another name, then issue it.

---

## Decisions taken

> **Status: provisional. Every decision below MUST be confirmed with the business before release.**
>
> The statement leaves these points open, and each one blocks at least one story. To keep development moving, the team has taken a provisional decision for each, based on the statement and common insurance practice, and written down the reasoning.
>
> - Each decision is kept in one documented place (a rule, a setting or a message), so it can be changed if the business disagrees, without redesigning the feature.
> - Business confirmation is tracked in the **Confirmed** column. A decision stays "Pending" until the business confirms or corrects it.
> - If the business corrects a decision, the affected stories and acceptance criteria are updated before the change is built.

### For business confirmation (review these first)

| Type | Item | What to confirm |
|---|---|---|
| **Deviation from the statement** | D19 | A valid quote (within 30 days) whose start date has passed cannot be issued or reviewed. R02 would allow issuing it. |
| **Deviation from the statement** | D16 | The quote form requires the creator's name, a fifth field beyond the four that R01 lists. |
| **Interpretation** | D9 | "Valid for 30 days from its creation" is read as valid through C+29, not C+30. |
| **Interpretation** | S1.2 AC2 | "Between 10,000 and 2,000,000" is read as including both ends. |
| **Known limitation** | D16 | Self-review is checked by typed names only: spelling variants count as different people. |
| **Known limitation** | D16 | After a decline, the same quote can be created again and sent to another reviewer. |
| **Known limitation** | D17 | Endorsements are not reviewed: a policy can be raised above the review limit without review. |
| **Known limitation** | D8 | Each movement is rounded on its own, so totals may differ by a few cents from an exact calculation. |

| # | Decision | Reasoning | Confirmed |
|---|----------|-----------|-----------|
| D1 | **A second agent reviews quotes** (revised: no Underwriter role). The reviewer must be a different agent from the quote's creator (D16). | The statement allows a single agent role and R07 only asks for review "by a person". A second pair of eyes on large risks meets R07 without adding a role. | Pending |
| D2 | **The review limit starts at 500,000.00:** quotes with an insured value above it need review. | The 10% loading prices the extra risk, but it does not check it. 500,000 is the amount the statement already treats as large, so it is the starting value. D4 lets the business change it later. | Pending |
| D3 | **The reviewer is identified by a declared name, not verified** (revised: no role). | Sign-in is out of scope, so the system cannot check who approves. Each review records the reviewer's name, date, decision and reason, so it can still be traced. | Pending |
| D4 | **The review limit can be changed in one system setting**, without changing how the rule works. Only the review limit changes: the 10% loading threshold stays at 500,000.00, as the statement sets it. **How to change the rule (R07):** 1) the business decides the new limit; 2) the team updates the single setting; 3) the new limit applies to quotes created from then on, and existing quotes keep their review decision (D21). The technical specification gives the setting's name and the exact steps. | R07 asks how the rule can be changed. One setting lets the business change the limit. The technical specification names it. | Pending |
| D5 | **"Days remaining" is compared with the real number of days in the term (365, or 366 if the term includes 29 February).** | The statement defines the term by calendar dates, not as 365 days. A fixed 365 would refund more than the premium on a 366-day term. | Pending |
| D6 | **The effective date counts as a remaining day.** Days remaining = from the effective date to the term end date, both included. | The change applies from the effective date. Cancelling on the start date then refunds the full premium, and a change on the last day is not always 0.00. | Pending |
| D7 | **Amounts are rounded to two decimals, half away from zero** (0.005 → 0.01; −0.005 → −0.01). | The statement requires two decimals but not how to round. This is the usual commercial rounding and matches a spreadsheet's ROUND, which agents use today. | Pending |
| D8 | **Each amount is rounded once, at the end of its calculation.** Annual premium: base × rate, plus loading, then round, then apply the 150.00 minimum. Endorsements and cancellations: calculated from the two-decimal premiums, then the final amount is rounded. Each movement is rounded on its own and never adjusted afterwards, so the total of all movements may differ by a few cents from an exact calculation. This is accepted. | Rounding in the middle changes results (Office, 512,345.67: 676.30 if rounded once at the end, 676.29 if the base is rounded first). | Pending |
| D9 | **The creation day is day 1 of the quote's 30 days.** Valid through C+29, expired from C+30, by calendar date. **Interpretation of R01:** "valid for 30 days from its creation" can also be read as valid through C+30 (counting from the day after creation). The business must confirm which reading it means. | The statement counts the term the same way: the first day counts and the period ends the day before. | Pending |
| D10 | **Every premium movement creates a new policy version:** the issue (version 1, effective on the start date), each endorsement, and the cancellation. Each version shows its number, effective date, insured value, annual premium and the movement that created it. The cancellation version has a premium in force of 0.00 from its effective date. Version numbers go up by one with each movement, in the order they are recorded. **Timeline:** versions are ordered by effective date, and by version number when two share a date. **The version in force on a date** is the last one in the timeline whose effective date is on or before that date; **currently in force** means on T. Before the start date, version 1 is shown as the premium in force, marked "cover starts on [start date]". | The statement's list of premium movements gives one simple rule, so the history reads as one timeline. Changes can be dated in the future, so "in force" depends on the effective date. | Pending |
| D11 | **A policy can be endorsed any number of times** while it is Active, with any effective date that is T or later and within the term (revised: the earlier "on or after the latest version" restriction was removed because it contradicted R03). The new insured value applies from the effective date, included (D6), **until the next change already scheduled after it** (or the term end). Changes already scheduled later stay as recorded, and their movements are not touched. | The statement sets no limit and allows any date today or later within the term (R03); R05 shows "versions" in the plural. Charging the new endorsement only up to the next scheduled change keeps every earlier movement correct, so nothing recorded is altered (NFR1). | Pending |
| D12 | **"Who" is declared on each form** (revised: no role field). The issue, endorse, cancel and review forms ask for the agent's name, plus a required check box: "I confirm this action is correct and I accept responsibility for it." (revised: the earlier wording "I am authorized" was removed, because the system has no notion of authorization; OS1). The name is required, cannot be only spaces, and is at most 200 characters (as in D25). The name and confirmation are recorded with the action. The date and time are set by the system. | Sign-in is out of scope (OS1), so identity cannot be verified. Asking each time, with an explicit confirmation, makes the person accountable for every recorded action. | Pending |
| D13 | **"Why" is a required "Reason" text typed by the person** on the issue, endorse, cancel and review forms. | The movement type is already recorded separately (R05), so a system-filled "why" would only repeat it. A free text avoids inventing a list of reasons. | Pending |
| D14 | **Search results are shown 10 per page** (fixed). | The statement only requires pagination. 10 keeps each page easy to scan. | Pending |
| D15 | **Policy status is worked out from dates and events:** **Active** from issue until the term end date, including before the start date, unless cancelled; before the start date the status is shown as "Active, cover starts [start date]". **Cancelled** from the moment a cancellation is recorded, even if its effective date is later; until that date the status is shown as "Cancelled, cover ends [day before the effective date]", so agents can see the cover is still running. It stays Cancelled after the end date. **Expired** from the day after the term end date, if never cancelled. | R06 names only these three statuses. A policy that has not started yet must be Active, or it could not be endorsed or cancelled (R03, R04). Marking it Cancelled on recording blocks any later endorsement, as R04 requires, while cover still follows the effective date (D10). | Pending |
| D16 | **A quote's reviewer must not be the person who created it.** The quote form asks for the creator's name. **Addition to R01:** R01 lists four fields for a quote (business name, business type, insured value, start date); the creator's name is a fifth, required field. It records who created the quote and does not change the quote's data or price. The business must confirm it. A review where the reviewer's name matches it (ignoring upper/lower case and spaces at the start and end) is refused. | With a single agent role, this is the only thing that makes the review a check by a second person (D1). Names are declared, not verified (D3), so it stops accidental self-approval, not deliberate misuse; the records allow an audit. **Known limitation:** different spellings of the same name (accents, extra spaces inside the name, nicknames) are treated as different people. Only sign-in, which is out of scope (OS1), would solve this. **Known limitation:** after a decline, an agent can create the same quote again and send it to another reviewer. Each quote is reviewed on its own; the declined quote and its reason stay visible in the quote list (S1.4) for audit. | Pending |
| D17 | **Endorsements are not reviewed** (revised: the earlier rule refusing increases above the review limit was removed because it contradicted R03). Any new insured value within 10,000.00–2,000,000.00 is accepted. **Known limitation:** a policy issued below the review limit can be raised above it by endorsement without any review. | R03 allows any change of the insured value within the range, and R07 asks for review of quotes only. The statement is followed; the gap is left visible for the business to decide. | Pending |
| D18 | **A cancellation can have any effective date that is T or later and within the term** (revised: the earlier "on or after the latest version" restriction was removed because it contradicted R04). The refund returns exactly what was charged for the days from the effective date to the term end: for each period of the timeline in that range, the annual premium in force in that period × its days ÷ days in term, added up. Endorsements scheduled after the effective date never take effect, so what they charged is returned as part of this. Everything is recorded in the one cancellation movement, with the breakdown by period shown. A policy can be cancelled only once. | R04 allows any date today or later within the term. Reversing scheduled endorsements inside the cancellation returns exactly what was charged for cover that will never exist, without altering any recorded movement (NFR1), and keeps the statement's three movement types. | Pending |
| D19 | **A quote whose start date is before today cannot be issued or reviewed.** The agent creates a new quote. **Deviation from R02:** R02 allows any quote within its 30-day validity to be issued; this rule also refuses valid quotes whose start date has passed. The business must confirm it. | R01 requires the start date to be today or later, and R03 and R04 never allow past dates. Issuing a quote created earlier with a start date now in the past would create cover for days that have already gone by. | Pending |
| D20 | **The new insured value of an endorsement must be between 10,000.00 and 2,000,000.00 and different from the current one.** | The statement's range applies to every insured value. Re-entering the same value changes nothing, so it is refused. A different value whose movement comes out at 0.00 (both premiums at the 150.00 minimum, or a small difference that rounds to 0.00) is allowed and recorded, because the cover really changed (R05, NFR1). | Pending |
| D21 | **Whether a quote needs review is decided when the quote is created and saved with it.** Changing the limit affects only new quotes. | The agent sees the same answer every time they open the quote, and a quote cannot gain or lose the review mark after it was created. | Pending |
| D22 | **Approval does not extend a quote's validity.** An approved quote that expires before it is issued cannot be issued, and the agent creates a new quote. | R02 says an expired quote cannot be issued, with no exceptions. | Pending |
| D23 | **Each movement shows two dates:** its effective date and the date and time it was recorded. | R05 asks for "date" without saying which. Both are needed: the effective date drives the amount, and the recorded date answers NFR1's "when". | Pending |
| D24 | **Search rules:** one search box matches either field; policy number is an exact match; business name matches any part of the name; neither cares about upper/lower case. Results are listed newest issued first. Policy numbers are assigned by the system at issue, are unique, never change, are never reused, and are shown on every policy screen. Their exact format is not set here (left to the technical specification). | R06 does not say how to match. Policy numbers identify one policy, so exact match; business names are often remembered in part. A fixed order keeps pages stable. | Pending |
| D25 | **The business name is required, at most 200 characters,** ignoring spaces at the start and end. | R01 requires a business name but sets no limits. 200 fits any real business name. | Pending |
| D26 | **The minimal quote review is a "Must":** the review rule, the "Needs review" mark, blocking the issue, approve, and the self-review block (D16). Decline is not. | Issuing already refuses quotes that need review (S2.1). If approval were cut, quotes above the limit could never be issued, which would break R02. Without a role, the self-review block is what makes the review meaningful, so it cannot be cut. | Pending |
| D27 | **A term starting on 29 February ends on 28 February the next year** (366 days). The missing anniversary (29 February) is taken as the next day that exists, 1 March, and the term ends the day before. Example: 29 Feb 2028 → 28 Feb 2029. | The statement's "same calendar date one year later" does not exist for 29 February, and refusing that start date would break R01. This keeps D5 true (a term that includes 29 February has 366 days) and gives the customer the whole of February. | Pending |
| D28 | **A minimal quote list is added** (S1.4): it lists quotes with their key details and review status, can be filtered to "Needs review", and uses 10 per page, newest first. | The statement has no way to find an existing quote. Without one, a quote can only be issued right after it is created (against R02's 30-day validity), and a second agent can never reach a quote to review it (R07, D1). It reuses existing rules (D14). | Pending |
| D29 | **Expired quotes and expired policies must be demonstrable in the browser** without waiting for real time to pass. How is left to the technical specification. | R02 (expired quote cannot be issued) and R06 (Expired filter) would otherwise only be visible after 30 days or a year, so they could not be accepted in a demo. | Pending |

**Resulting formulas (D5–D8, D11, D18):**
- **Base premium:** the annual premium in force on the change's effective date (D10).
- **Endorsement:** (new annual premium − base premium) × days covered ÷ days in term, where days covered runs from the effective date to the day before the next change already scheduled after it, or to the term end if there is none (D11). A positive result is additional premium; a negative one is return premium.
- **Cancellation refund:** for each period of the timeline from the effective date to the term end, the annual premium in force in that period × its days ÷ days in term, added up (D18). Recorded as one cancellation movement, with the breakdown by period shown.
- With no scheduled changes after the effective date, "days covered" equals "days remaining" and the formulas reduce to the simple case.
- Example: term 15 March 2027 – 14 March 2028 (366 days). Cancellation effective 15 September 2027 → 182 days remaining → 2,970.00 × 182 ÷ 366 = 1,476.8852… → rounded once at the end (D7, D8) → **1,476.89**.

---

## Out of scope

Excluded because `prueba/ENUNCIADO.md` says so, directly or by setting a fixed limit, or because the statement does not define it and the team will not assume it.

| # | Out of scope | Statement |
|---|--------------|-----------|
| OS1 | **Authentication**: sign-in, user accounts, passwords, and role permissions. There is one agent role; names are declared, not verified (D3, D12). | "Authentication is out of scope: you may assume a single agent role." |
| OS2 | **Endorsements that change anything other than the insured value** (business name, business type, start date, term). | "In this exercise, the only change is to the insured value." |
| OS3 | **Currencies other than euros.** | "All amounts are in euros with two decimals." |
| OS4 | **Business types other than** Office, Retail shop, Restaurant and Workshop. | The rate table lists only these four. |
| OS5 | **Terms other than 12 months** (shorter or longer). | "A term is 12 months." |
| OS6 | **Time zones.** "Today" is used as a calendar date only. No time zone, country or location is assumed. **Requirement kept in scope:** every agent and every rule use the same "today" at any moment, so two agents never get different answers for the same action; which time zone that is, is not set here. | The statement uses "today" (R01, R03, R04) but names no time zone, and Northgate is "a fictional insurer" with no location. |

---

## Priorities and cut list

The statement expects that not everything will be finished in about 4 hours. If time runs short, work is cut from the bottom up.

| Priority | Scope | Stories |
|---|---|---|
| **Must** | Running app, quoting, issuing, search, history, endorsement, cancellation, traceability, clear messages (R01–R06, NFR1, NFR2). Minimal review (R07): the rule, the "Needs review" mark, blocking the issue, approve, and the self-review block (D26) | Epics 0–5, except the items listed under Should and Could (including S1.4 quote list, D28; S1.5, S1.6 review rule and mark); S6.1 (approve only), D16 |
| **Should** | None | — |
| **Could** | Decline a quote; the "No policies found" message; showing "cover starts on" before the start date | S6.1 AC6, S3.1 AC5, D10 note |

---

## Questions for the business

None open. Every question raised so far is answered under Decisions taken.
