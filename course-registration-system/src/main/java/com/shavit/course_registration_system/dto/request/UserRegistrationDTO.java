package com.shavit.course_registration_system.dto.request; // Updated package

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class UserRegistrationDTO {
    @NotBlank(message = "Government ID is required")
    @Size(min = 9, max = 9, message = "ID must be exactly 9 digits")
    private String govId;

    @NotBlank(message = "First name is required")
    @Size(min = 2, message = "First name must be at least 2 characters")
    @Pattern(regexp = "^[\\u0590-\\u05FF]+$", message = "First name must be in Hebrew only")
    private String firstName;

    @NotBlank(message = "Last name is required")
    @Size(min = 2, message = "Last name must be at least 2 characters")
    @Pattern(regexp = "^[\\u0590-\\u05FF]+$", message = "Last name must be in Hebrew only")
    private String lastName;

    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email format")
    private String email;

    @NotBlank
    // 4. Password: Over 5 characters (minimum 6), must contain both letters and numbers
    @Size(min = 6, message = "Password must be over 5 characters")
    @Pattern(regexp = "^(?=.*[A-Za-z])(?=.*\\d).+$", message = "Password must contain both letters and numbers")
    private String password;
}