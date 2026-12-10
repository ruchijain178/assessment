# AI Prompt and Use Record

No credentials or sensitive learner data were included in prompts.

| Activity and original prompt/request | AI contribution | Decision and verification |
|---|---|---|
| Implementation: "Inspect the Spring Boot starter and implement one bounded offering with enrollment, drops, FIFO waitlist promotion, prerequisite assumptions, REST endpoints, focused tests, and documentation." | Proposed synchronized course state, REST/service/domain classes, result records/statuses, and focused JUnit cases. | Accepted the bounded state and synchronization approach. Edited the fixed prerequisite and result behavior, and accepted the simplified FIFO promotion logic. Removed redundant prerequisite state and verified duplicate requests cannot alter an existing waitlist entry. Independently reviewed the implementation and ran tests. |
| Review: "Review the implementation for duplicate enrollment/waitlist, repeated drops, capacity, FIFO, invalid input, and concurrency edge cases." | Suggested duplicate checks and an exactly-two-enrollment concurrency test. | Accepted duplicate guards and the concurrency test. Rejected broader persistence and registration features as outside scope. |
| Repository organization: "Organize the existing project into meaningful folders, keep source/test/configuration/documentation appropriate, remove only confirmed redundant files, create a professional README, and create a docs folder." | Proposed package folders, moved implementation into `controller`, `domain`, `dto`, and `service`, and moved assessment documents into `docs`. | Accepted after the user approved the proposed structure. Created the README and removed only generated `target/` output and the redundant starter `HELP.md` after Maven verification. |

The repository-organization request was followed by the factual approval, "Approve and proceed." No separate conversation or implementation contribution beyond this work is recorded.

## Policy verification

The implementation requires `INTRODUCTION_TO_JAVA` for
`JAVA-101` ([CourseOffering.java](../src/main/java/com/schwab/assessment/domain/CourseOffering.java)).

Prerequisite Policy: Eligibility is evaluated ONCE at enroll time. Ineligible learners are rejected with PREREQUISITE_NOT_MET and never enter the waitlist. Therefore promotion is pure FIFO and does not need to skip or recheck, because the waitlist invariant guarantees only eligible learners are queued. Duplicate checks run BEFORE prerequisite checks, so a duplicate cannot change existing state.

- This matches the design document and test
  `doesNotAddIneligibleLearnerToFullWaitlist`.

No application logic inconsistency was found.

## Acceptance criteria mapping

| Criterion | Implementation | Test |
|---|---|---|
| Available capacity and prerequisite | `enroll()` checks prerequisite before capacity and adds eligible learners to `enrolled` | `enrollsWhenCapacityIsAvailable`; `rejectsLearnerWithoutPrerequisite` |
| Full capacity, waitlist, and duplicates | Full eligible learners are appended once to `waitlist`; duplicate IDs are checked | `eligibleLearnerWaitlistsWhenFullAndDuplicateRequestDoesNotDuplicate` |
| Drop promotion and FIFO | `drop()` removes an enrolled ID and `promoteNextWaitlistedLearner()` promotes from the front | `promotesEarliestWaitlistedLearnerInFifoOrder` |
| Ineligible learner | The prerequisite policy documented above is enforced | `rejectsLearnerWithoutPrerequisite`; `doesNotAddIneligibleLearnerToFullWaitlist`; `duplicateWithoutPrerequisiteDoesNotChangeOriginalWaitlistEntry` |
| Invalid requests and repeated drops | Blank IDs are rejected; a second drop and drops for unknown or waitlisted learners are `NOT_ENROLLED` without state changes | `repeatedDropAndInvalidDropLeaveStateUnchanged`; `droppingUnknownOrWaitlistedLearnerLeavesStateUnchanged` |
| Focused and concurrent tests | Synchronized mutations and waitlist/enrollment snapshots | 13 course tests, plus context test; `concurrentEnrollmentsRespectCapacity`, `concurrentDuplicateEnrollmentCreatesOneEnrolledEntry`, and `concurrentDuplicateWaitlistRequestCreatesOneWaitlistEntry` |
| AI-assisted engineering record | This record documents original prompts, decisions, and verification | This document and linked design/README |

## Review, test, and smoke-test evidence

- **Code reviewed:** capacity and duplicate checks, prerequisite and waitlist
  policy, drop/promotion behavior, REST status mapping, and final folder layout.
- **Tests executed:** `mvnw.cmd clean test` after the final review updates
  reported 14 tests with 0 failures and 0 errors: 13 course tests and
  1 Spring context test.
- **Application smoke-tested:** `mvnw.cmd spring-boot:run` started successfully;
  an HTTP POST enrolled `organized-smoke` for `JAVA-101`, and a GET snapshot
  returned application state.
- **Generated cleanup verified:** `mvnw.cmd clean` completed successfully and
  removed `target/`.
