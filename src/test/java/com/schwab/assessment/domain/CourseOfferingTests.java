package com.schwab.assessment.domain;

import com.schwab.assessment.dto.DropResult;
import com.schwab.assessment.dto.DropStatus;
import com.schwab.assessment.dto.EnrollmentResult;
import com.schwab.assessment.dto.EnrollmentStatus;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.CountDownLatch;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CourseOfferingTests {
    private static final Set<String> PREREQUISITE =
            Set.of("INTRODUCTION_TO_JAVA");

    @Test
    void enrollsWhenCapacityIsAvailable() {
        CourseOffering offering = new CourseOffering();

        EnrollmentResult result = offering.enroll("learner-1", PREREQUISITE);

        assertEquals(EnrollmentStatus.ENROLLED, result.status());
        assertEquals(Set.of("learner-1"), offering.snapshot().enrolled());
    }

    @Test
    void eligibleLearnerWaitlistsWhenFullAndDuplicateRequestDoesNotDuplicate() {
        CourseOffering offering = fullOffering();

        EnrollmentResult first = offering.enroll("waiter", PREREQUISITE);
        EnrollmentResult duplicate = offering.enroll("waiter", PREREQUISITE);

        assertEquals(EnrollmentStatus.WAITLISTED, first.status());
        assertEquals(EnrollmentStatus.ALREADY_WAITLISTED, duplicate.status());
        assertEquals(List.of("waiter"), offering.snapshot().waitlist());
    }

    @Test
    void promotesEarliestWaitlistedLearnerInFifoOrder() {
        CourseOffering offering = fullOffering();
        offering.enroll("waiter-1", PREREQUISITE);
        offering.enroll("waiter-2", PREREQUISITE);

        DropResult drop = offering.drop("learner-1");

        assertEquals(DropStatus.DROPPED_AND_PROMOTED, drop.status());
        assertEquals("waiter-1", drop.promotedLearnerId());
        assertTrue(offering.snapshot().enrolled().contains("waiter-1"));
        assertEquals(List.of("waiter-2"), offering.snapshot().waitlist());
    }

    @Test
    void rejectsLearnerWithoutPrerequisite() {
        CourseOffering offering = new CourseOffering();

        EnrollmentResult result = offering.enroll("learner-1", Set.of());

        assertEquals(EnrollmentStatus.PREREQUISITE_NOT_MET, result.status());
        assertFalse(result.accepted());
        assertTrue(offering.snapshot().enrolled().isEmpty());
        assertTrue(offering.snapshot().waitlist().isEmpty());
    }

    @Test
    void invalidEnrollmentRequestsLeaveExistingStateUnchanged() {
        CourseOffering offering = fullOffering();
        offering.enroll("waiter", PREREQUISITE);
        var before = offering.snapshot();

        EnrollmentResult nullLearnerId = offering.enroll(null, PREREQUISITE);
        EnrollmentResult blankLearnerId = offering.enroll("  ", PREREQUISITE);
        EnrollmentResult nullPrerequisites = offering.enroll("new-learner", null);

        assertEquals(EnrollmentStatus.INVALID_REQUEST, nullLearnerId.status());
        assertEquals(EnrollmentStatus.INVALID_REQUEST, blankLearnerId.status());
        assertEquals(EnrollmentStatus.PREREQUISITE_NOT_MET,
                nullPrerequisites.status());
        assertEquals(before, offering.snapshot());
    }

    @Test
    void doesNotAddIneligibleLearnerToFullWaitlist() {
        CourseOffering offering = fullOffering();

        EnrollmentResult result = offering.enroll("ineligible", Set.of());

        assertEquals(EnrollmentStatus.PREREQUISITE_NOT_MET, result.status());
        assertTrue(offering.snapshot().waitlist().isEmpty());
    }

    @Test
    void duplicateWithoutPrerequisiteDoesNotChangeOriginalWaitlistEntry() {
        CourseOffering offering = fullOffering();
        offering.enroll("waiter", PREREQUISITE);

        EnrollmentResult duplicate =
                offering.enroll("waiter", Set.of());

        DropResult drop = offering.drop("learner-1");

        assertEquals(EnrollmentStatus.ALREADY_WAITLISTED, duplicate.status());
        assertFalse(duplicate.accepted());
        assertEquals(DropStatus.DROPPED_AND_PROMOTED, drop.status());
        assertEquals("waiter", drop.promotedLearnerId());
        assertTrue(offering.snapshot().enrolled().contains("waiter"));
        assertTrue(offering.snapshot().waitlist().isEmpty());
    }

    @Test
    void droppingUnknownOrWaitlistedLearnerLeavesStateUnchanged() {
        CourseOffering offering = fullOffering();
        offering.enroll("waiter", PREREQUISITE);
        var before = offering.snapshot();

        DropResult unknownLearner = offering.drop("unknown");
        DropResult waitlistedLearner = offering.drop("waiter");

        assertEquals(DropStatus.NOT_ENROLLED, unknownLearner.status());
        assertEquals("Learner is not enrolled", unknownLearner.message());
        assertEquals(DropStatus.NOT_ENROLLED, waitlistedLearner.status());
        assertEquals("Learner is not enrolled", waitlistedLearner.message());
        assertEquals(before, offering.snapshot());
    }

    @Test
    void concurrentDuplicateEnrollmentCreatesOneEnrolledEntry() throws Exception {
        CourseOffering offering = new CourseOffering();
        ExecutorService pool = Executors.newFixedThreadPool(8);
        CountDownLatch start = new CountDownLatch(1);
        List<Future<EnrollmentResult>> futures = new ArrayList<>();

        try {
            for (int i = 0; i < 20; i++) {
                futures.add(pool.submit(() -> {
                    start.await();
                    return offering.enroll("same-learner", PREREQUISITE);
                }));
            }

            start.countDown();
            int enrolledCount = 0;
            int alreadyEnrolledCount = 0;
            for (Future<EnrollmentResult> future : futures) {
                EnrollmentStatus status = future.get().status();
                if (status == EnrollmentStatus.ENROLLED) {
                    enrolledCount++;
                } else if (status == EnrollmentStatus.ALREADY_ENROLLED) {
                    alreadyEnrolledCount++;
                }
            }

            assertEquals(1, enrolledCount);
            assertEquals(19, alreadyEnrolledCount);
            assertEquals(Set.of("same-learner"), offering.snapshot().enrolled());
            assertTrue(offering.snapshot().waitlist().isEmpty());
        } finally {
            pool.shutdownNow();
        }
    }

    @Test
    void concurrentDuplicateWaitlistRequestCreatesOneWaitlistEntry() throws Exception {
        CourseOffering offering = fullOffering();
        ExecutorService pool = Executors.newFixedThreadPool(8);
        CountDownLatch start = new CountDownLatch(1);
        List<Future<EnrollmentResult>> futures = new ArrayList<>();

        try {
            for (int i = 0; i < 20; i++) {
                futures.add(pool.submit(() -> {
                    start.await();
                    return offering.enroll("same-learner", PREREQUISITE);
                }));
            }

            start.countDown();
            int waitlistedCount = 0;
            int duplicateWaitlistCount = 0;
            for (Future<EnrollmentResult> future : futures) {
                EnrollmentStatus status = future.get().status();
                if (status == EnrollmentStatus.WAITLISTED) {
                    waitlistedCount++;
                } else if (status == EnrollmentStatus.ALREADY_WAITLISTED) {
                    duplicateWaitlistCount++;
                }
            }

            assertEquals(1, waitlistedCount);
            assertEquals(19, duplicateWaitlistCount);
            assertEquals(List.of("same-learner"), offering.snapshot().waitlist());
        } finally {
            pool.shutdownNow();
        }
    }

    @Test
    void repeatedDropAndInvalidDropLeaveStateUnchanged() {
        CourseOffering offering = fullOffering();
        offering.enroll("waiter", PREREQUISITE);

        DropResult repeated = offering.drop("learner-1");
        DropResult repeatedAgain = offering.drop("learner-1");
        DropResult invalid = offering.drop(" ");

        assertEquals(DropStatus.DROPPED_AND_PROMOTED, repeated.status());
        assertEquals(DropStatus.NOT_ENROLLED, repeatedAgain.status());
        assertEquals(DropStatus.INVALID_REQUEST, invalid.status());
        assertEquals(Set.of("learner-2", "waiter"),
                offering.snapshot().enrolled());
    }

    @Test
    void duplicateEnrollmentAfterDroppingCanEnrollAgain() {
        CourseOffering offering = fullOffering();
        offering.drop("learner-1");

        EnrollmentResult result = offering.enroll("learner-1", PREREQUISITE);

        assertEquals(EnrollmentStatus.ENROLLED, result.status());
        assertNull(offering.snapshot().waitlist().stream()
                .filter("learner-1"::equals)
                .findFirst()
                .orElse(null));
    }

    @Test
    void concurrentEnrollmentsRespectCapacity() throws Exception {
        CourseOffering offering = new CourseOffering();
        ExecutorService pool = Executors.newFixedThreadPool(8);
        CountDownLatch start = new CountDownLatch(1);
        List<Future<EnrollmentResult>> futures = new ArrayList<>();

        try {
            for (int i = 0; i < 20; i++) {
                final String learnerId = "learner-" + i;
                futures.add(pool.submit(() -> {
                    start.await();
                    return offering.enroll(learnerId, PREREQUISITE);
                }));
            }

            start.countDown();
            int enrolled = 0;
            int waitlisted = 0;
            for (Future<EnrollmentResult> future : futures) {
                EnrollmentStatus status = future.get().status();
                if (status == EnrollmentStatus.ENROLLED) {
                    enrolled++;
                } else if (status == EnrollmentStatus.WAITLISTED) {
                    waitlisted++;
                }
            }

            assertEquals(2, enrolled);
            assertEquals(18, waitlisted);
            assertEquals(2, offering.snapshot().enrolled().size());
        } finally {
            pool.shutdownNow();
        }
    }

    private static CourseOffering fullOffering() {
        CourseOffering offering = new CourseOffering();
        offering.enroll("learner-1", PREREQUISITE);
        offering.enroll("learner-2", PREREQUISITE);
        return offering;
    }
}
