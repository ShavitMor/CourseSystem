package com.shavit.course_registration_system.dto.response; // Updated package

import com.shavit.course_registration_system.model.Role;
import lombok.Data;
import java.time.LocalDateTime;

@Data
public class UserResponseDTO {
    private String govId; // Changed from Long id to govId
    private String firstName;
    private String lastName;
    private String email;
    private Role role;
    private LocalDateTime createdAt;
}