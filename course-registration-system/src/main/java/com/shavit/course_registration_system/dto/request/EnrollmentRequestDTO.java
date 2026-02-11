package com.shavit.course_registration_system.dto.request; // Updated package

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class EnrollmentRequestDTO {

    @NotBlank(message = "Course number is required")
    private String courseNumber;
}