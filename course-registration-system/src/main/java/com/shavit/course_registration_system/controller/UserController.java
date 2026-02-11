package com.shavit.course_registration_system.controller;

import java.security.Principal;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.shavit.course_registration_system.dto.request.StudentUpdateDTO;
import com.shavit.course_registration_system.dto.request.UserRegistrationDTO;
import com.shavit.course_registration_system.dto.response.UserResponseDTO;
import com.shavit.course_registration_system.service.UserService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @PostMapping("/register")
    public ResponseEntity<UserResponseDTO> registerStudent(@RequestBody @Valid UserRegistrationDTO registrationDTO) {
        UserResponseDTO response = userService.registerStudent(registrationDTO);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @GetMapping("/me")
    public ResponseEntity<UserResponseDTO> getCurrentUser(Principal principal) {
        // principal.getName() returns the govId (as we defined in JwtService)
        String govId = principal.getName();
        return ResponseEntity.ok(userService.getUserDetails(govId));
    }

    @PutMapping("/me")
    public ResponseEntity<UserResponseDTO> updateCurrentUser(
            Principal principal,
            @Valid @RequestBody StudentUpdateDTO updateDTO) {

        String govId = principal.getName();
        return ResponseEntity.ok(userService.updateStudentDetails(govId, updateDTO));
    }

}