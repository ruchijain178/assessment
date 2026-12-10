package com.schwab.assessment.dto;

import java.util.List;
import java.util.Set;

public record OfferingSnapshot(
        String offeringId,
        int capacity,
        Set<String> enrolled,
        List<String> waitlist) {
}
