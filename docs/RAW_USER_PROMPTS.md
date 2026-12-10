# Raw User Prompts

This file preserves the user messages from this conversation in chronological
order for comparison with `AI_PROMPT_RECORD.md`. It contains user messages only;
assistant replies, tool output, and system/developer instructions are omitted.

## 1. Assessment task

```text
[pom.xml]

Problem Statement
Implement enrollment, dropping, and FIFO waitlist promotion for one course offering in the provided starter
project. A learner may enroll only once. When the course is full, eligible learners join the waitlist. If a seat
opens, promote the earliest eligible learner. Use the starter's data model; if none is provided, a small service or
command-line prototype with an in-memory store is sufficient.
State the prerequisite and waitlist assumptions. In particular, define whether an ineligible learner is skipped or
remains waiting, and apply that policy consistently.
Acceptance Criteria
1. Enrollment succeeds when capacity remains and the learner satisfies the stated prerequisite rule.
2. When full, an eligible learner joins the waitlist once; duplicate enrollment requests do not create duplicate
records.
3. Dropping an enrolled learner opens a seat and promotes the earliest eligible waitlisted learner according to
the documented eligibility policy.
4. An ineligible learner is not enrolled or promoted. The documented policy for skipping or retaining that
learner is applied consistently.
5. Invalid requests and duplicate drops return clear results without corrupting enrollment, capacity, or waitlist
state.
6. Tests cover available capacity, full capacity, duplicate requests, FIFO promotion, prerequisite failure, and
invalid or repeated drops. If the starter uses concurrent requests, preserve its transaction or locking pattern
and add a focused concurrency test where practical.
7. Use AI for at least one engineering activity. Record the prompts used, relevant AI response or summary,
whether each suggestion was accepted, edited, or rejected, and how the resulting work was verified.
Scope Boundaries
Implement only one offering's enrollment, drop, and waitlist-promotion slice; do not build the full
registration product.

Do not add a frontend, course catalog, payments, identity integrations, multi-term registration,
deployment, or a new database unless the starter project requires it.
Do not implement separate greenfield, brownfield, and ambiguous scenarios. Work in the supplied starter;
otherwise use the minimal service or CLI fallback described above.
State the prerequisite and waitlist assumptions; do not build a configurable policy engine.
Deliverables
Runnable code for the scoped feature and focused automated tests.
A design specification describing the service boundary, relevant data/API design, enrollment and capacity
invariants, waitlist-promotion rule, concurrency or persistence approach, and key assumptions or tradeoffs.
Keep it proportionate to this bounded feature.
An AI prompt and use record containing the prompts used, relevant response excerpts or summaries, how
suggestions were accepted, edited, or rejected, and the files or decisions they informed. Include verification
evidence for AI-assisted changes.
Brief setup and run instructions, including the commands used to execute the tests.
A concise summary of limitations or follow-up risks discovered within scope.
```

## 2. Repository organization

```text
I have already started working on this assessment, but the project files are not well organized.

First, inspect the existing project and understand its structure.

I want you to:

1. Organize the files into meaningful folders, following standard project conventions.
2. Keep source code, tests, configuration and documentation in their appropriate locations.
3. Remove redundant or temporary files only after confirming they are not required.
4. Create a professional README.md explaining the project, its functionality, technology stack, folder structure, setup and execution instructions.
5. Create a docs folder for the remaining assessment documentation.
Before making changes, show me your proposed folder structure and identify which existing files you plan to move, modify or remove.

Preserve the existing implementation and ensure the project continues to build and run.
```

## 3. State consistency review

```text
I reviewed the CourseOffering implementation and identified a potential state-consistency issue.

Please address the following:

1. Review whether `learnerPrerequisites` is necessary. Since ineligible learners are rejected before entering the waitlist, remove redundant eligibility state if it is not required.
2. Ensure duplicate enrollment or waitlist requests cannot modify the eligibility or state of an existing learner.
3. Simplify the promotion logic consistently with the chosen policy: ineligible learners are rejected before waitlisting.
4. Add a regression test for this scenario:

- Course is full.
- An eligible learner joins the waitlist.
- The same learner submits a duplicate request without the prerequisite.
- The duplicate is rejected.
- After a seat opens, the original waitlisted learner is still promoted.
5. Add a concurrency test where multiple simultaneous requests use the same learner ID. Verify that only one enrollment is created and no duplicate waitlist entry exists.
6. Review synchronization and collection usage for unnecessary complexity, without changing the existing architecture.
7. Update the design specification to accurately explain the prerequisite and waitlist policy.
Run the complete test suite after the changes.

Do not introduce a database, frontend, additional infrastructure, or unrelated refactoring.

Finally, explain the changes made, why they were necessary, and provide the actual test results.
```

## 4. Final review points

```text
The latest implementation looks good. I have a few final review points.

1. Improve concurrency test resource cleanup so executors are always shut down, even when assertions or futures fail.
2. Add tests for null learner ID, blank learner ID during enrollment, and null prerequisite input.
3. Verify invalid enrollment requests leave the existing enrollment and waitlist state unchanged.
4. Review whether the existing promotion loop should remain defensive or be simplified. Explain your reasoning before changing it.
5. Run the complete Maven test suite and report the actual results.
Avoid unrelated refactoring. Preserve the existing business logic and architecture.
```

## 5. Build and tests

```text
Build project and run tests
```

## 6. REST smoke test

```text
repeat the REST smoke test.
```

## 7. Commit and push request

```text
commit and push code to https://github.com/ruchijain178/assessment
```
