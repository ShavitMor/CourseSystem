package com.shavit.course_registration_system.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class LoginRequest {

    @NotBlank(message = "Government ID is required")
    private String govId;

    @NotBlank(message = "Password is required")
    private String password;
}