# Course Waitlist Design

## Scope and service boundary

This service implements enrollment, dropping, and waitlist promotion for the single
offering `JAVA-101`. It has an in-memory Spring service and REST endpoints:

- `POST /offerings/JAVA-101/enrollments`
- `DELETE /offerings/JAVA-101/enrollments/{learnerId}`
- `GET /offerings/JAVA-101`

An enrollment request is `{"learnerId":"learner-1","completedPrerequisites":["INTRODUCTION_TO_JAVA"]}`.
The offering has capacity 2 and requires `INTRODUCTION_TO_JAVA`.

## State and invariants

The offering keeps:

- enrolled learner IDs,
- an insertion-ordered waitlist.

All mutations are serialized by a synchronized offering monitor. The invariant is
that enrolled contains no more than two unique learner IDs and no learner appears
both as enrolled and waitlisted. A learner can be waitlisted only once.

## Enrollment and drop behavior

1. A blank or missing learner ID is invalid.
2. If already enrolled or waitlisted, duplicate requests return a clear result.
3. Learners missing `INTRODUCTION_TO_JAVA` follow the prerequisite policy below.
4. Eligible learners are enrolled while capacity remains.
5. Once capacity is full, eligible learners join the waitlist in FIFO order.
6. Only enrolled learners can drop. Dropping one removes it and promotes the learner
   at the front of the waitlist; waitlisted learners cannot cancel their entry.

Prerequisite Policy: Eligibility is evaluated ONCE at enroll time. Ineligible learners are rejected with PREREQUISITE_NOT_MET and never enter the waitlist. Therefore promotion is pure FIFO and does not need to skip or recheck, because the waitlist invariant guarantees only eligible learners are queued. Duplicate checks run BEFORE prerequisite checks, so a duplicate cannot change existing state.

## Concurrency and persistence

The starter has no persistence model, so the bounded implementation uses an
in-memory store. The synchronized mutation boundaries make the state safe for
concurrent calls in one JVM. A focused concurrency test submits 20 simultaneous
enrollment requests and verifies exactly two enrollments and 18 waitlist entries.
The store is process-local and is not durable or suitable across application
instances.

## Tradeoffs

The prerequisite set is supplied in the request for this bounded prototype.
Production identity and prerequisite data are deliberately out of scope.
