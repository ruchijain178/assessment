package com.schwab.assessment.domain;

import com.schwab.assessment.dto.DropResult;
import com.schwab.assessment.dto.DropStatus;
import com.schwab.assessment.dto.EnrollmentResult;
import com.schwab.assessment.dto.EnrollmentStatus;
import com.schwab.assessment.dto.OfferingSnapshot;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.LinkedHashSet;
import java.util.Set;

public class CourseOffering {
    private static final String OFFERING_ID = "JAVA-101";
    private static final int CAPACITY = 2;
    private static final Set<String> REQUIRED_PREREQUISITES =
            Set.of("INTRODUCTION_TO_JAVA");

    private final Set<String> enrolled = new LinkedHashSet<>();
    private final Deque<String> waitlist = new ArrayDeque<>();

    public EnrollmentResult enroll(String learnerId, Set<String> completedPrerequisites) {
        if (learnerId == null || learnerId.isBlank()) {
            return EnrollmentResult.rejected(EnrollmentStatus.INVALID_REQUEST,
                    "learnerId is required");
        }

        Set<String> prerequisites = completedPrerequisites == null
                ? Set.of()
                : new LinkedHashSet<>(completedPrerequisites);

        synchronized (this) {
            if (enrolled.contains(learnerId)) {
                return EnrollmentResult.rejected(EnrollmentStatus.ALREADY_ENROLLED,
                        "Learner is already enrolled");
            }
            if (waitlist.contains(learnerId)) {
                return EnrollmentResult.rejected(EnrollmentStatus.ALREADY_WAITLISTED,
                        "Learner is already on the waitlist");
            }
            if (!prerequisites.containsAll(REQUIRED_PREREQUISITES)) {
                return EnrollmentResult.rejected(EnrollmentStatus.PREREQUISITE_NOT_MET,
                        "Learner has not completed INTRODUCTION_TO_JAVA");
            }
            if (enrolled.size() < CAPACITY) {
                enrolled.add(learnerId);
                return EnrollmentResult.accepted(EnrollmentStatus.ENROLLED, learnerId);
            }

            waitlist.addLast(learnerId);
            return EnrollmentResult.accepted(EnrollmentStatus.WAITLISTED, learnerId);
        }
    }

    public DropResult drop(String learnerId) {
        if (learnerId == null || learnerId.isBlank()) {
            return DropResult.rejected(DropStatus.INVALID_REQUEST,
                    "learnerId is required");
        }

        synchronized (this) {
            if (!enrolled.remove(learnerId)) {
                return DropResult.rejected(DropStatus.NOT_ENROLLED,
                        "Learner is not enrolled");
            }

            String promotedLearner = promoteNextWaitlistedLearner();
            if (promotedLearner == null) {
                return DropResult.accepted(DropStatus.DROPPED,
                        learnerId, null);
            }
            return DropResult.accepted(DropStatus.DROPPED_AND_PROMOTED,
                    learnerId, promotedLearner);
        }
    }

    private String promoteNextWaitlistedLearner() {
        if (waitlist.isEmpty() || enrolled.size() >= CAPACITY) {
            return null;
        }

        String candidate = waitlist.removeFirst();
        enrolled.add(candidate);
        return candidate;
    }

    public OfferingSnapshot snapshot() {
        synchronized (this) {
            return new OfferingSnapshot(OFFERING_ID, CAPACITY,
                    Set.copyOf(enrolled), waitlist.stream().toList());
        }
    }
}
