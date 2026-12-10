# Course Waitlist Assessment

A bounded Spring Boot service for the enrollment, drop, and FIFO waitlist workflow of one course offering.

## Functionality

- Enrolls eligible learners while a two-seat capacity remains.
- Requires `INTRODUCTION_TO_JAVA`.
- Adds eligible learners to a FIFO waitlist when the offering is full.
- Promotes the earliest learner in the FIFO waitlist after a drop.
- Prevents duplicate enrollment and waitlist records.
- Returns clear statuses for invalid requests and repeated drops.
- Preserves state safely across concurrent calls within one JVM.

## Technology Stack

- Java 21
- Spring Boot 4.2
- Spring Web MVC
- Maven / Maven Wrapper
- JUnit 5

## Project Structure

```text
.
|-- pom.xml
|-- mvnw
|-- mvnw.cmd
|-- README.md
|-- docs/
|   |-- DESIGN.md
|   `-- AI_PROMPT_RECORD.md
`-- src/
    |-- main/
    |   |-- java/com/schwab/assessment/
    |   |   |-- AssessmentApplication.java
    |   |   |-- controller/
    |   |   |-- dto/
    |   |   |-- domain/
    |   |   `-- service/
    |   `-- resources/
    |       `-- application.properties
    `-- test/
        `-- java/com/schwab/assessment/
            |-- AssessmentApplicationTests.java
            `-- domain/CourseOfferingTests.java
```

## Setup

### Prerequisites

- JDK 21
- Windows Command Prompt or PowerShell
- No database or external service is required

Verify Java:

```cmd
java -version
```

## Build and Test

Run the complete test suite from the project directory:

```cmd
mvnw.cmd test
```

## Run

```cmd
mvnw.cmd spring-boot:run
```

The application starts at `http://localhost:8080`.

## REST API

### Enroll a learner

```cmd
curl -H "Content-Type: application/json" -d "{\"learnerId\":\"learner-1\",\"completedPrerequisites\":[\"INTRODUCTION_TO_JAVA\"]}" http://localhost:8080/offerings/JAVA-101/enrollments
```

### Drop an enrolled learner

```cmd
curl -X DELETE http://localhost:8080/offerings/JAVA-101/enrollments/learner-1
```

### View offering state

```cmd
curl http://localhost:8080/offerings/JAVA-101
```

## Documentation

- [Design specification](docs/DESIGN.md)
- [AI prompt and use record](docs/AI_PROMPT_RECORD.md)

## Limitations

- State is process-local and lost when the application restarts.
- The implementation supports only `JAVA-101` and one fixed prerequisite.
- Prerequisite completion is supplied by the caller; no identity or transcript service is integrated.
- Waitlisted learners cannot drop or cancel their waitlist entry.
- Concurrency safety applies within one application instance, not across multiple instances.
- Prerequisite Policy: Eligibility is evaluated ONCE at enroll time. Ineligible learners are rejected with PREREQUISITE_NOT_MET and never enter the waitlist. Therefore promotion is pure FIFO and does not need to skip or recheck, because the waitlist invariant guarantees only eligible learners are queued. Duplicate checks run BEFORE prerequisite checks, so a duplicate cannot change existing state.
