package com.shavit.course_registration_system.dto.request;

import jakarta.validation.constraints.*;
import lombok.Data;

import java.time.LocalDate;

@Data
public class CourseRequestDTO {

    @NotBlank(message = "Course number is required")
    @Size(min = 3, max = 20, message = "Course number must be between 3 and 20 characters")
    // אופציונלי: אם יש פורמט קבוע (למשל אותיות-מקף-מספרים)
    // @Pattern(regexp = "^[A-Z]+-\\d+$", message = "Format must be like CS-101")
    private String courseNumber;

    @NotBlank(message = "Course name is required")
    @Size(min = 2, max = 100, message = "Course name must be between 2 and 100 characters")
    private String name;

    @NotNull(message = "Course academic year is required")
    @Min(value = 2026, message = "Academic year cannot be before 2026")
    @Max(value = 2100, message = "Academic year seems too far in the future")
    private Integer academicYear;

    @NotNull(message = "Start date is required")
    @Future(message = "Start date must be in the future")
    private LocalDate startDate;

    @NotNull(message = "End date is required")
    private LocalDate endDate;

    @AssertTrue(message = "End date must be after start date")
    public boolean isEndDateValid() {

        if (startDate == null || endDate == null) {
            return true; // Validation for nulls is handled by @NotNull
        }
        return endDate.isAfter(startDate);
    }
}