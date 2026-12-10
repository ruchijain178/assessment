package com.schwab.assessment.controller;

import com.schwab.assessment.dto.DropResult;
import com.schwab.assessment.dto.EnrollRequest;
import com.schwab.assessment.dto.EnrollmentResult;
import com.schwab.assessment.dto.OfferingSnapshot;
import com.schwab.assessment.service.EnrollmentService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/offerings")
public class CourseController {
    private final EnrollmentService service;

    public CourseController(EnrollmentService service) {
        this.service = service;
    }

    @PostMapping("/JAVA-101/enrollments")
    public ResponseEntity<EnrollmentResult> enroll(@Valid@RequestBody EnrollRequest request) {
        EnrollmentResult result = service.enroll(request.learnerId(), request.completedPrerequisites());

        HttpStatus status = switch (result.status()) {
            case ENROLLED, WAITLISTED -> HttpStatus.CREATED;
            case ALREADY_ENROLLED, ALREADY_WAITLISTED -> HttpStatus.CONFLICT;
            case PREREQUISITE_NOT_MET -> HttpStatus.UNPROCESSABLE_CONTENT;
            case INVALID_REQUEST -> HttpStatus.BAD_REQUEST;
        };
        return ResponseEntity.status(status).body(result);
    }

    @DeleteMapping("/JAVA-101/enrollments/{learnerId}")
    public ResponseEntity<DropResult> drop(@PathVariable String learnerId) {
        DropResult result = service.drop(learnerId);
        HttpStatus status = switch (result.status()) {
            case DROPPED, DROPPED_AND_PROMOTED -> HttpStatus.OK;
            case NOT_ENROLLED -> HttpStatus.CONFLICT;
            case INVALID_REQUEST -> HttpStatus.BAD_REQUEST;
        };
        return ResponseEntity.status(status).body(result);
    }

    @GetMapping("/JAVA-101")
    public OfferingSnapshot snapshot() {
        return service.snapshot();
    }
}
