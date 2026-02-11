package com.shavit.course_registration_system.controller;

import java.security.Principal;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.shavit.course_registration_system.dto.request.EnrollmentRequestDTO;
import com.shavit.course_registration_system.dto.response.EnrollmentResponseDTO;
import com.shavit.course_registration_system.service.EnrollmentService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/enrollments")
@RequiredArgsConstructor
public class EnrollmentController {

    private final EnrollmentService enrollmentService;

    @PostMapping
    public ResponseEntity<EnrollmentResponseDTO> enrollStudent(
            @RequestBody @Valid EnrollmentRequestDTO requestDTO,
            Principal principal // This object holds the logged-in user details (from Token)
    ) {
        String userGovId = principal.getName(); // Extracts the GovID from the token
        EnrollmentResponseDTO response = enrollmentService.enrollStudent(userGovId, requestDTO);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @GetMapping("/my-courses")
    public ResponseEntity<List<EnrollmentResponseDTO>> getMyCourses(
            Principal principal
    ) {
        String userGovId = principal.getName();
        return ResponseEntity.ok(enrollmentService.getStudentEnrollments(userGovId));
    }

    @DeleteMapping("/{courseNum}")
    public ResponseEntity<Void> cancelEnrollment(
            Principal principal,
            @PathVariable String courseNum) {

        String govId = principal.getName();
        enrollmentService.cancelEnrollment(govId, courseNum);

        return ResponseEntity.noContent().build();
    }
}