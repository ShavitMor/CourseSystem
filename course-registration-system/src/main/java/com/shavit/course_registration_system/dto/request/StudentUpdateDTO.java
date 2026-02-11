package com.shavit.course_registration_system.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class StudentUpdateDTO {

    @Size(min = 2, message = "First name must contain at least 2 characters")
    @Pattern(regexp = "^[\\u0590-\\u05FF]+$", message = "First name must be in Hebrew only")
    private String firstName;

    @Size(min = 2, message = "Last name must contain at least 2 characters")
    @Pattern(regexp = "^[\\u0590-\\u05FF]+$", message = "Last name must be in Hebrew only")
    private String lastName;

    @Email(message = "Invalid email address")
    private String email;

    @Size(min = 6, message = "Password must contain at least 6 characters")
    @Pattern(regexp = "^(?=.*[A-Za-z])(?=.*\\d).+$", message = "Password must combine letters and numbers")
    private String password;
}