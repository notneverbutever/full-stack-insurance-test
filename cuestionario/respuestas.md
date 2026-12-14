# Answers

Write each answer under the block with the same id. Decision first, then reasoning. Do not copy the scenario back; use its figures and constraints.

---

## Q01
*About 200 words.*

I would prioritize investigating and optimizing the query execution plan and indexing strategy before considering infrastructure changes. The fact that performance degrades only for customers with more than 200k orders strongly suggests a data-distribution or query-plan issue rather than a general application bottleneck.

First, I would compare the actual execution plan for a fast customer against a slow one. I would check for index scans, key lookups, excessive sorting, parameter sniffing, and differences in estimated versus actual row counts. I would also review Query Store to identify whether the execution plan or query performance changed around Monday, even without a deployment. Statistics updates, data growth, or plan recompilation could explain the timing.

My first optimization would be to evaluate a composite index on (customer_id, status, created_at DESC), including the columns required by the screen. I would validate its impact against representative workloads before deploying it.

With three developers, I would assign one to database diagnostics, another to reproduce and benchmark the issue, and the third to investigate recent data or infrastructure changes.

I would postpone hardware upgrades, query rewrites, and architectural changes until evidence justifies them. Increasing CPU capacity might hide the problem without fixing its cause.

I would change my approach if execution plans showed the query was already efficient, or if CPU pressure came from unrelated workloads. In that case, I would investigate blocking, concurrent queries, and resource contention.

---

## Q02
*Write the message itself, 120-200 words.*

We are currently investigating an issue affecting the internal document upload service. Since 14:10 today, approximately 35% of upload attempts have failed, potentially affecting employees who need to submit documents for the upcoming payroll run on Friday at 17:00.

The service is still partially operational, but we cannot guarantee that all employees can successfully upload their documents. Our initial investigation points to a possible storage capacity limitation, although this has not yet been confirmed.

My recommendation is to prioritize the configuration-based recovery. I can implement the proposed change within approximately one hour, provided our investigation confirms that storage quota is the root cause. We will then validate the service with test uploads and monitor the failure rate.

I will provide another update within one hour, even if the issue remains unresolved. If the configuration change is insufficient, I will escalate the capacity request to Infrastructure immediately. Their typical turnaround is one business day, so I will communicate any risk to Friday's payroll deadline as soon as we have better visibility.

I will keep you informed of progress and any changes to the recovery timeline.

---

## Q03
*About 250 words.*

I would choose a modular monolith with a clearly defined API layer, rather than starting with microservices. Given the five-month deadline, six developers, and predominantly relational data, this provides a good balance between maintainability, delivery speed, and operational reliability.

I would structure the backend around business capabilities, keeping each module responsible for its own domain logic and exposing well-defined interfaces. For example, authentication and authorization, partner integration, customer management, pricing, orders, and document generation. Pricing and document generation would have particularly clear boundaries because they change weekly and may eventually need independent scaling or deployment.

I would expose versioned REST APIs through an API gateway, with separate authentication policies, rate limiting, and partner-specific access controls. The SPA and external partners would consume the same core business services, but through appropriately secured API contracts. I would also implement centralized logging, monitoring, health checks, automated testing, and CI/CD from the beginning.

What I give up is independent deployment and scaling for every business capability. However, I avoid the additional complexity of distributed transactions, inter-service communication, service discovery, and distributed troubleshooting.

I would discard microservices, Kubernetes-based orchestration, and event-driven architecture as default choices. They introduce operational overhead that this team and timeline may not justify. I would still use asynchronous processing for document generation if it involves long-running operations.

I would reconsider this decision if pricing or document generation developed significantly different scaling requirements, required independent release cycles, or became a reliability bottleneck. I would extract those modules into services based on measurable business and operational needs, not simply because the architecture allows it.

Finally, 99.9% availability requires deliberate design: redundancy, backups, graceful degradation, monitoring, and tested recovery procedures. Architecture alone cannot guarantee that SLA.

---

## Q04
*About 200-250 words.*

I would prioritize eliminating duplicated discount logic and separating business responsibilities from orchestration. The biggest risk is not the size of the classes itself; it is having business rules implemented in multiple places, creating inconsistent calculations and increasing the likelihood of production defects.

On the backend, I would refactor the OrderService into smaller Spring-managed components with clear responsibilities. The OrderService would remain as an orchestration layer coordinating these components. I would also introduce unit tests around discount calculations and integration tests for the order workflow.

On the Angular side, I would extract HTTP communication into services, move discount calculations to the backend as the single source of truth, and keep the component responsible for UI state, form interactions, and presentation. The frontend could request discount previews from the API rather than independently implementing the rules.

I would deliberately allow some duplication in frontend validation, particularly required fields and basic format checks. This improves user experience by providing immediate feedback without unnecessary API calls. However, these checks would never replace backend validation.

I would avoid introducing microservices, CQRS, or additional architectural layers just to reduce class size. With four developers, maintainability and straightforward testing matter more than architectural complexity.

I would reconsider the approach if discount calculations became computationally expensive, required real-time external data, or needed independent versioning for different business partners.

---

## Q05
*About 250 words.*

I would not commit to the 34 point story as currently defined. I would split it into smaller, independently demonstrable increments and commit only to a well-defined first slice that fits the remaining sprint capacity. With 30 points of velocity and eight working days remaining, committing to the entire story would create unnecessary delivery risk.

First, I would ask the Product Owner "What is the minimum business outcome the sponsor expects to see at the sprint review: successfully uploading a document, or completing the entire document submission and approval process?" This distinction determines the scope of the first increment.

I would propose the following slices:
1. Basic document upload: authenticated suppliers can upload supported files, which are stored and associated with their registration.
2. File validation and failure handling: enforce file types, size limits, and provide meaningful error messages.
3. Security: malware scanning and quarantine before documents become available.
4. Approval workflow: reviewers can inspect, approve, or reject submitted documents.
For this sprint, I would target the first slice, provided its estimated effort fits the team's remaining capacity. I would demonstrate a working end-to-end upload rather than deliver partially implemented functionality.

Initial acceptance criteria:
- An authenticated supplier can upload an allowed document.
- The document is associated with the correct supplier registration.
- A successful upload returns a confirmation.
- Failed uploads provide a meaningful error without creating an incomplete registration record.
- Unauthorized users cannot upload documents.
I would not postpone security requirements that are mandatory before production. However, I would defer the complete approval workflow and advanced failure handling until their requirements are clarified.

I would change my plan if malware scanning or approval were mandatory prerequisites for any upload, or if the sponsor required a production-ready feature rather than a demonstrable increment. In that case, I would renegotiate scope and expectations with the Product Owner rather than compromise security or quality.

---

## Q06
*About 200-250 words.*

I would treat this as a thread or connection exhaustion problem until proven otherwise, and prioritize containing the partner integration without rolling back the entire release. The timing of the regression, increasing thread count, socket errors, and low CPU utilization suggest requests may be waiting on external I/O rather than consuming processing resources.

First, I would investigate:
1. Thread behavior: Capture thread dumps during an incident and identify whether request threads are blocked waiting for partner responses, connection acquisition, or socket reads.
2. HTTP client configuration: Inspect connection pool limits, connection timeouts, read timeouts, and whether connections are properly released.
3. Thread pool metrics: Check active threads, queued requests, rejected tasks, and connection pool utilization across all three instances.
4. Data mapping: Profile the new mapping layer to determine whether it introduces unexpected synchronization, excessive allocations, or blocking operations.
I would also correlate partner response times with our p95 latency to establish whether the two incidents share the same timeline.

Immediate containment: I would introduce a strict timeout for partner calls, bounded connection pools, and a circuit breaker to prevent slow partner responses from exhausting application resources. If possible, I would temporarily disable the integration through a feature flag while preserving the regulatory changes. I would also consider limiting concurrent partner requests.

I would assign two developers to diagnostics, one to implement containment, one to validate the regulatory functionality, and one to coordinate deployment and monitoring.

I would postpone major refactoring, infrastructure scaling, and a full rollback. Increasing instance count could simply move the bottleneck to the partner or database.

I would change my approach if thread dumps showed threads were not blocked on partner I/O, or if connection pools were healthy. That would shift my investigation toward the mapping layer, database contention, or another shared resource.

My priority is to restore predictable latency while preserving the regulatory requirements, then implement a permanent fix supported by production measurements.

---

## Q07
*Write the message itself, 120-200 words.*

I agree that our current Angular codebase has maintainability issues and that both the state management library and framework upgrades deserve attention. However, I don't support combining these changes into the next sprint, especially with a major client release only three weeks away.

Replacing the state management library and upgrading two major framework versions simultaneously introduces significant regression risks. It also makes troubleshooting harder because, if something breaks, we will have multiple major changes to investigate. Our priority right now should be protecting release stability and meeting the client's expectations.

Instead, I propose splitting this initiative into two phases:

Phase 1 - Before the client release:

- Identify the most problematic areas of the current state management implementation.
- Address critical maintainability issues through small, isolated refactoring.
- Add or strengthen regression tests around the affected functionality.
- Avoid introducing new dependencies or changing framework versions.

Phase 2 - After the release:

- Evaluate alternative state management libraries against our actual requirements.
- Assess framework upgrade compatibility and migration effort.
- Create a migration plan with incremental steps, testing, and rollback considerations.

I'm not rejecting the technical improvements; I'm asking us to sequence them responsibly. We should reserve time for technical debt without putting a committed client release at unnecessary risk.

Let's agree on the highest-impact pain points and address those first. We can schedule the broader modernization as a separate, properly scoped initiative.

---

## Q08
*About 200-250 words.*

I would introduce NgRx Store as the centralized state management solution, using a feature-based structure and explicit actions, reducers, and selectors. With 40 screens expected within a year, the current service-based approach is likely to become increasingly difficult to maintain, particularly when multiple screens depend on the same data.

I would start by identifying three shared state domains:
- Filters: Store the selected filters so navigation between screens preserves the user's context.
- Selected order: Maintain a single source of truth for the selected order, ensuring updates made in the detail screen are reflected in the order list and dashboard.
- Notifications: Handle server-push events through an appropriate effect or integration service, dispatching actions to update the notification state.

I would use NgRx Effects for asynchronous operations and server communication, selectors for derived state, and reducers for predictable state transitions. Components would consume observable state rather than maintain independent copies of shared data.

What I give up is some implementation simplicity. NgRx introduces boilerplate, additional concepts, and a learning curve, particularly for the junior developer. I would address this through consistent conventions, documentation, and incremental adoption rather than migrating everything at once.

I would discard the idea of moving every piece of component state into the global store. Temporary UI state, such as whether a dropdown is open or a local form is being edited, should remain component-owned.

I would reconsider this decision if the application remained relatively small or the team struggled to maintain NgRx effectively. In that case, Angular Signals combined with focused services could provide a simpler alternative.

My goal is not to centralize everything, but to make shared state predictable, consistent, and scalable as the application grows.

---

## Q09
*About 250-300 words.*

I would choose an incremental migration strategy, keeping the monolith operational while progressively moving functionality to the cloud. With 12 months, eight developers, no automated tests, and a strict downtime requirement, a full rewrite or big-bang migration would introduce unacceptable business risk.

I would organize the migration into four phases:

1. Stabilization and assessment (Months 1-2)
- Inventory application dependencies, integrations, stored procedures, and infrastructure.
- Identify the two modules responsible for most incidents.
- Establish baseline performance and monitoring.
- Introduce automated regression and integration tests around critical business workflows.
- Identify database dependencies and stored procedure ownership.

2. Cloud foundation (Months 3-4)
- Provision the managed cloud environment, networking, security, logging, and monitoring.
- Containerize the existing application if supported by its application server.
- Validate SQL Server connectivity and integration compatibility.
- Establish automated deployment pipelines.

3. Incremental application migration (Months 5-9)
- Extract the frequently changing business-rules module first, provided its dependencies allow independent deployment.
- Migrate the second incident-prone module after establishing regression tests and clear integration boundaries.
- Progressively migrate lower-risk modules and external integrations.
- Keep SQL Server initially to avoid combining application and database migrations.

4. Production cutover and stabilization (Months 10-12)
- Gradually redirect production traffic to the cloud, starting with low-risk functionality.
- Validate transactions, integrations, data consistency, and performance.
- Monitor availability, latency, and error rates against agreed targets.
- Maintain rollback procedures until each migration is validated.
- Perform disaster recovery and failover tests before decommissioning the original environment.

I would discard the idea of rewriting all 400 stored procedures, replacing SQL Server immediately, or introducing microservices everywhere. These changes increase scope without necessarily delivering business value.

I would change the plan if licensing, latency, regulatory constraints, or application-server compatibility made the existing architecture unsuitable for cloud hosting. In that case, I would reconsider the migration boundaries and hosting model rather than force the original approach.

---

## Q10
*About 200-250 words.*

I would start with SQL Server, using a dedicated events table with a customer-oriented indexing strategy, rather than introducing Cosmos DB immediately. The team already has strong SQL Server expertise, and the nightly reporting requirement involves relational joins. Introducing another database would increase operational complexity and potentially exceed the budget without proven benefits.

I would design the table around the dominant access pattern:
- Store common attributes as relational columns and type-specific attributes in a JSON column.
- Create a composite index on (customer_id, event_timestamp DESC) to efficiently retrieve the latest 50 events per customer.
- Use pagination rather than loading large event histories.
- Partition the table by date if data retention and query volume justify it.
- Keep reporting queries optimized and consider a reporting view or dedicated read model if necessary.
What I give up is the schema flexibility and potentially independent horizontal scalability offered by Cosmos DB. However, SQL Server provides sufficient flexibility for varying event attributes while keeping reporting straightforward.

I would discard a fully normalized model with separate tables for all 30 event types because it would complicate querying and maintenance. I would also avoid introducing Kafka or additional infrastructure unless ingestion requirements justify it.

I would reconsider Cosmos DB if event ingestion or read throughput exceeded SQL Server's capacity, if independent horizontal scaling became necessary, or if the workload required predictable low-latency access at significantly higher volumes. Before deciding, I would benchmark representative workloads and validate storage, indexing, and licensing costs against the 2,500 monthly budget.

---

## Q11
*About 250-300 words.*

I would not implement traditional application logging of complete request and response payloads. I would first establish exactly what evidence the auditor legally requires, then implement a dedicated, encrypted, and access-controlled audit storage mechanism outside the synchronous request path. Compliance is the leading requirement, but it does not justify unrestricted exposure of personal data or compromising API availability.

I would approach this in four areas:
- Audit capture: Implement a Spring Boot filter or interceptor to capture the required request and response data. Stream payloads to avoid loading entire 2 MB documents into memory. Use asynchronous processing with a durable messaging mechanism, such as Kafka, to decouple audit persistence from API execution.
- Data protection: Encrypt data in transit and at rest, restrict access through role-based permissions, and maintain immutable audit records. Mask or tokenize national ID numbers wherever full values are not explicitly required for dispute resolution.
- Performance: Keep audit processing outside the synchronous response path, use bounded queues and backpressure, and monitor ingestion failures, queue depth, and API latency. I would establish a mechanism to prevent requests from silently bypassing mandatory audit capture.
- Retention and governance: Implement seven-year retention policies, controlled retrieval, access auditing, and automated expiration after the retention period.
I would discard writing complete payloads directly to application logs or synchronously inserting large audit records into the operational database. Both approaches introduce performance, security, and storage concerns.

I would also challenge the assumption that every field must be retained. The privacy officer and auditor should agree on the minimum evidence necessary to satisfy the legal requirement.

I would change the implementation if regulations explicitly required synchronous confirmation of durable audit persistence before accepting a request. In that case, I would introduce a durable acknowledgment mechanism and account for its latency implications.

Finally, I would validate the architecture through load testing at peak throughput and calculate seven-year storage and infrastructure costs before production approval.

---

## Q12
*About 250 words.*

I would not remove the approval process or introduce a generic checkbox to bypass it. I would propose a risk-based approval workflow that accelerates low-value purchases while preserving mandatory controls for purchases above 50,000. This addresses the sales director's concern without violating the compliance requirement.

First, I would clarify the business rules with both stakeholders and the Product Owner:
- Which purchase amounts require approval?
- Is a single approver sufficient below 50,000?
- Are there exceptions for urgent purchases?
- Can approval authority be delegated?
- Does the second approver need to be independent of the first?
I would translate the agreement into these requirements:

Functional requirements:
- Purchase orders below 50,000 follow a simplified approval workflow, targeting same-day completion.
- Purchase orders above 50,000 require two independent approvals before submission.
- Approval decisions, timestamps, approver identities, and status changes must be recorded in an auditable history.
- Users cannot bypass mandatory approvals through UI controls or direct API requests.
- Rejected purchase orders must return to the requester with a recorded reason.
Non-functional requirements:
- Approval processing must provide timely status updates.
- The workflow must enforce role-based access control.
- All approval actions must be traceable and auditable.
- Existing purchase-order data and approval history must remain consistent.
I would discard the generic skip-approval checkbox because it creates a security and compliance loophole rather than implementing a business rule.

With six developers and three weeks, I would prioritize the workflow rules, authorization, audit trail, and automated tests before UI enhancements.

I would reconsider the design if compliance identified additional regulatory thresholds or if the business demonstrated that certain purchase categories require different approval policies. Any exception would need explicit authorization and documented controls, not an informal bypass.

---

## Q13
*Write the note itself, 120-200 words.*

My recommendation is to approve a two-week delay to complete automated contract testing and introduce a mandatory pipeline quality gate before onboarding the second partner.

The last three releases generated four integration defects, resulting in approximately 120 hours of support effort. Based on that experience, proceeding without additional safeguards exposes the business to recurring integration failures, operational disruption, and increased support costs.

The proposed investment is approximately 80 developer hours across two developers. This is a measurable, one-time investment compared with the 120 support hours already consumed by recent defects. It also establishes reusable testing capabilities that benefit future partner integrations, rather than addressing each failure individually.

I recognize that delaying onboarding has commercial and operational implications. However, maintaining the original date without improving integration validation transfers unnecessary technical risk into production.

Decision required: I need your approval to move the onboarding date by two weeks and allocate the two developers to this work. If the original date remains mandatory, we should explicitly agree on the additional production risk and support coverage required.

---

## Q14
*About 200 words.*

I would first profile the Angular application to identify how much rendering work each WebSocket update triggers. However, the existing implementation already exposes three potential performance problems: default change detection, missing trackBy, and repeated execution of a custom pipe across 800 rows.

What I check first:
- Use Chrome DevTools Performance to identify long tasks, scripting time, and rendering bottlenecks during WebSocket updates.
- Inspect Angular change detection to determine whether every incoming message triggers checks across all 800 rows.
- Check whether the WebSocket updates the entire collection or only the affected order.
- Measure the execution frequency and cost of the relative-time pipe.

What I change now:
- Add trackBy to *ngFor so Angular can preserve existing DOM elements.
- Implement OnPush change detection to reduce unnecessary component checks.
- Replace the custom pipe with a pure pipe or cached calculation, avoiding repeated expensive computations.
- Update only the affected order instead of rebuilding the entire collection.

I would validate each change independently and test on a representative mid-range laptop before Friday's release.

What I postpone or discard: I would avoid immediately introducing virtual scrolling, replacing WebSockets, or migrating to a different state management library. Those changes introduce additional complexity before we understand the bottleneck.

I would change my approach if profiling showed that DOM rendering was not the primary issue, but rather excessive WebSocket processing, expensive calculations, or memory pressure. In that case, I would prioritize batching updates, throttling noncritical events, or moving expensive computations outside the rendering path.

---

## Q15
*About 250 words.*

I would keep the shared library but reduce its coupling and prevent unnecessary coordinated deployments. The main issue is that code reuse has introduced deployment dependencies between otherwise independent services.

Several design principles are in tension:
- DRY: Avoiding duplicated code through shared functionality.
- Loose coupling: Services should not depend on unrelated changes in shared components.
- Single Responsibility Principle: The library combines 120 helpers with potentially unrelated responsibilities.
- Independent deployability: Services should be able to release changes without coordinating with others.

What I do now:
- Audit the 120 methods and identify which services actually use them.
- Group helpers by responsibility, such as validation, formatting, and date handling.
- Identify business-specific logic that should belong to individual services.
- Introduce automated tests, semantic versioning, and backward compatibility.
- Avoid breaking changes before the upcoming release.

What I defer: I would postpone a complete rewrite, splitting every helper into separate artifacts, or introducing additional infrastructure. These changes are unnecessary risks with a release in three weeks.

Where I deliberately bend a principle: I would accept some code duplication when functionality represents different business rules or allows services to evolve independently. DRY should not become an excuse for tight coupling.

I would change my approach if usage analysis showed that most helpers were genuinely shared, stable, and cohesive. In that case, I would preserve the library and improve dependency management rather than fragmenting it unnecessarily.

---

## Q16
*Write the message itself, 120-200 words.*

I would recommend against making AI coding assistants mandatory across all developers at this stage. Instead, I propose continuing their use as an optional, measured productivity initiative.

During our six-week pilot, the number of code changes submitted for review increased by 30%. However, the time required to review those changes also increased by 25%. Additionally, two production defects were traced to AI-generated code that had not been properly reviewed, while automated test coverage remained unchanged.

These results suggest that AI helps developers produce code faster, but that does not necessarily translate into faster or safer software delivery. More code also creates additional review and maintenance responsibilities.

My recommendation is to continue the pilot with clear guidelines requiring human review and testing of all generated code. We should measure actual delivery time, defect rates, review effort, and maintainability before expanding adoption.

The decision I need is approval to continue a controlled evaluation rather than mandate adoption based on vendor productivity claims.
