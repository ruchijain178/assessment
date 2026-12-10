# AI Prompt and Use Record

The prompt text below is quoted verbatim from the assessment and user requests.
For the long assessment request, only relevant excerpts are reproduced. AI
contributions are summarized rather than presented as verbatim model responses.
No credentials or sensitive learner data were included in prompts.

## Prompts and decisions

### 1. Assessment implementation

**Prompt (verbatim excerpts):**

> Implement enrollment, dropping, and FIFO waitlist promotion for one course offering in the provided starter project.
>
> State the prerequisite and waitlist assumptions. In particular, define whether an ineligible learner is skipped or remains waiting, and apply that policy consistently.
>
> Deliverables: Runnable code for the scoped feature and focused automated tests; a design specification; an AI prompt and use record; brief setup and run instructions; and a concise summary of limitations or follow-up risks.

**AI contribution summary:** Inspected the Spring Boot starter and implemented the single-offering service, REST endpoints, result/request types, tests, and assessment documentation.

**Decision:** Used the existing Spring Boot project and an in-memory store, as allowed by the prompt. Set the example offering capacity to two and required `INTRODUCTION_TO_JAVA`. Ineligible learners are rejected before waitlisting. No database or broader registration platform was added.

**Files informed:** `src/main/java/com/schwab/assessment/domain/CourseOffering.java`, `controller/`, `service/`, `dto/`, `src/test/`, `docs/DESIGN.md`, and `README.md`.

**Verification:** Initial `mvnw.cmd test` run passed 9 tests (0 failures, 0 errors). Later test runs are recorded below.

### 2. Repository organization and README

**Prompt (verbatim excerpts):**

> First, inspect the existing project and understand its structure.
>
> Organize the files into meaningful folders, following standard project conventions.
>
> Keep source code, tests, configuration and documentation in their appropriate locations.
>
> Create a professional README.md explaining the project, its functionality, technology stack, folder structure, setup and execution instructions.
>
> Create a docs folder for the remaining assessment documentation.

**AI contribution summary:** Inspected the project, proposed a folder structure before changes, moved code into `controller`, `domain`, `dto`, and `service` packages, and moved assessment documents into `docs/`.

**Decision:** Proceeded after the user approved the proposal with “Approve and proceed.” Created the project README. Removed only generated `target/` output and the redundant starter `HELP.md` after confirming the tests/build worked.

**Files informed:** Java source and test paths, `README.md`, and `docs/DESIGN.md` / `docs/AI_PROMPT_RECORD.md`.

**Verification:** `mvnw.cmd clean test` passed 9 tests at the time; the application was then started and the enrollment and snapshot endpoints were smoke-tested.

### 3. Duplicate eligibility state and waitlist policy

**Prompt (verbatim excerpts):**

> Review whether `learnerPrerequisites` is necessary. Since ineligible learners are rejected before entering the waitlist, remove redundant eligibility state if it is not required.
>
> Ensure duplicate enrollment or waitlist requests cannot modify the eligibility or state of an existing learner.
>
> Add a regression test for this scenario:
> - Course is full.
> - An eligible learner joins the waitlist.
> - The same learner submits a duplicate request without the prerequisite.
> - The duplicate is rejected.
> - After a seat opens, the original waitlisted learner is still promoted.

**AI contribution summary:** Removed stored prerequisite results, kept duplicate checks before prerequisite checks, simplified promotion to consume the FIFO head, and added the requested regression test and same-ID concurrency coverage.

**Decision:** Accepted those changes because eligibility is decided at enrollment time and only eligible learners enter the queue. No application architecture or persistence changes were made.

**Files informed:** `CourseOffering.java`, `CourseOfferingTests.java`, and `docs/DESIGN.md`.

**Verification:** `mvnw.cmd clean test` passed 12 tests (0 failures, 0 errors) after these changes.

### 4. Final review and test robustness

**Prompt (verbatim excerpts):**

> Improve concurrency test resource cleanup so executors are always shut down, even when assertions or futures fail.
>
> Add tests for null learner ID, blank learner ID during enrollment, and null prerequisite input.
>
> Verify invalid enrollment requests leave the existing enrollment and waitlist state unchanged.
>
> Review whether the existing promotion loop should remain defensive or be simplified. Explain your reasoning before changing it.
>
> Run the complete Maven test suite and report the actual results.

**AI contribution summary:** Wrapped concurrent test executors in `finally` cleanup, added invalid-input/state-preservation tests, and simplified the promotion loop. The reasoning was that ineligible learners are rejected before waitlisting, while duplicate checks prevent a learner being inserted twice; thus the promotion loop need not skip invalid entries.

**Decision:** Accepted the targeted test and cleanup changes and the simpler FIFO promotion consistent with the queue invariant. No unrelated refactoring was performed.

**Files informed:** `CourseOffering.java`, `CourseOfferingTests.java`, and `docs/DESIGN.md`.

**Verification:** The final full Maven test command and result are recorded below.

## Policy and acceptance coverage

The implementation requires `INTRODUCTION_TO_JAVA` for `JAVA-101`. Ineligible
learners are rejected and do not enter the waitlist. Promotion is FIFO without
rechecking eligibility; duplicate requests are rejected before prerequisite
evaluation and cannot alter existing state.

| Acceptance criterion | Implementation and test |
|---|---|
| Enroll with available capacity when eligible | `CourseOffering.enroll()`; `enrollsWhenCapacityIsAvailable` |
| Full capacity waitlists eligible learners once | `CourseOffering.enroll()`; `eligibleLearnerWaitlistsWhenFullAndDuplicateRequestDoesNotDuplicate` |
| Drop promotes earliest waitlisted learner | `CourseOffering.drop()` / `promoteNextWaitlistedLearner()`; `promotesEarliestWaitlistedLearnerInFifoOrder` |
| Ineligible learners are not enrolled or waitlisted | `CourseOffering.enroll()`; `rejectsLearnerWithoutPrerequisite`, `doesNotAddIneligibleLearnerToFullWaitlist`, `duplicateWithoutPrerequisiteDoesNotChangeOriginalWaitlistEntry` |
| Invalid requests and duplicate drops preserve state | `CourseOffering.enroll()` / `drop()`; `invalidEnrollmentRequestsLeaveExistingStateUnchanged`, `repeatedDropAndInvalidDropLeaveStateUnchanged`, `droppingUnknownOrWaitlistedLearnerLeavesStateUnchanged` |
| Focused and concurrency tests | `CourseOfferingTests`; capacity, same-ID enrollment, and same-ID waitlist concurrency cases |

## Verification evidence

- **Code reviewed:** Capacity and duplicate checks, prerequisite and waitlist
  policy, promotion behavior, REST status mapping, and test cleanup.
- **Latest build/test run:** `mvnw.cmd clean verify` completed successfully
  against the current source with 14 tests (13 course tests and 1 Spring
  context test; 0 failures, 0 errors).
- **Application smoke test:** `mvnw.cmd spring-boot:run` started successfully;
  an HTTP POST enrolled `organized-smoke` and a GET returned the offering
  snapshot.
