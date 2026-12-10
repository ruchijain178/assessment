package com.schwab.assessment.dto;

public record DropResult(
        DropStatus status,
        String droppedLearnerId,
        String promotedLearnerId,
        String message,
        boolean accepted) {

    public static DropResult accepted(DropStatus status,
                                     String droppedLearnerId,
                                     String promotedLearnerId) {
        return new DropResult(status, droppedLearnerId, promotedLearnerId,
                status.name(), true);
    }

    public static DropResult rejected(DropStatus status, String message) {
        return new DropResult(status, null, null, message, false);
    }
}
