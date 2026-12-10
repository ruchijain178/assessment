package com.schwab.assessment.dto;

import jakarta.validation.constraints.NotBlank;
import java.util.Set;

public record EnrollRequest(
        @NotBlank(message = "learnerId is required")
        String learnerId,
        Set<String> completedPrerequisites) {
}