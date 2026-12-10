package com.schwab.assessment.service;

import com.schwab.assessment.domain.CourseOffering;
import com.schwab.assessment.dto.DropResult;
import com.schwab.assessment.dto.EnrollmentResult;
import com.schwab.assessment.dto.OfferingSnapshot;

import org.springframework.stereotype.Service;

import java.util.Set;

@Service
public class EnrollmentService {
    private final CourseOffering offering = new CourseOffering();

    public EnrollmentResult enroll(String learnerId, Set<String> completedPrerequisites) {
        return offering.enroll(learnerId, completedPrerequisites);
    }

    public DropResult drop(String learnerId) {
        return offering.drop(learnerId);
    }

    public OfferingSnapshot snapshot() {
        return offering.snapshot();
    }
}
