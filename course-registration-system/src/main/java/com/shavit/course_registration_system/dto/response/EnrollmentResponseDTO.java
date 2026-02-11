package com.shavit.course_registration_system.dto.response; // Updated package

import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class EnrollmentResponseDTO {
    private String courseNumber;
    private String courseName;
    private Integer grade;
    private LocalDateTime registrationDate;
    private LocalDate startDate;
    private LocalDate endDate;
}