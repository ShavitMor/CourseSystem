package com.shavit.course_registration_system.dto.response; // Updated package

import lombok.Data;
import java.time.LocalDate;

@Data
public class CourseResponseDTO {
    private String courseNumber;
    private String name;
    private String academicYear;
    private LocalDate startDate;
    private LocalDate endDate;
}