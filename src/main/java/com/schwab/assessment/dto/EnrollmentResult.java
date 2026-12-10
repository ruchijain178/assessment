package com.schwab.assessment.dto;

public record EnrollmentResult(
        EnrollmentStatus status,
        String learnerId,
        String message,
        boolean accepted) {

    public static EnrollmentResult accepted(EnrollmentStatus status, String learnerId) {
        return new EnrollmentResult(status, learnerId, status.name(), true);
    }

    public static EnrollmentResult rejected(EnrollmentStatus status, String message) {
        return new EnrollmentResult(status, null, message, false);
    }
}
