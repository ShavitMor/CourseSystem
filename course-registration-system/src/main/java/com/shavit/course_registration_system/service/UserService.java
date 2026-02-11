package com.shavit.course_registration_system.service;

import com.shavit.course_registration_system.exception.ResourceAlreadyExistsException;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.shavit.course_registration_system.dto.request.StudentUpdateDTO;
import com.shavit.course_registration_system.dto.request.UserRegistrationDTO;
import com.shavit.course_registration_system.dto.response.UserResponseDTO;
import com.shavit.course_registration_system.exception.InvalidOperationException;
import com.shavit.course_registration_system.exception.ResourceNotFoundException;
import com.shavit.course_registration_system.mapper.UserMapper;
import com.shavit.course_registration_system.model.Role;
import com.shavit.course_registration_system.model.User;
import com.shavit.course_registration_system.repository.UserRepository;
import com.shavit.course_registration_system.utils.IdValidator;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public UserResponseDTO registerStudent(UserRegistrationDTO registrationDTO) {
        if (userRepository.existsByGovId(registrationDTO.getGovId())) {
            throw new ResourceAlreadyExistsException("User with this Gov ID already exists: " + registrationDTO.getGovId());
        }
        if (userRepository.existsByEmail(registrationDTO.getEmail())) {
            throw new ResourceAlreadyExistsException("User with this email already exists: " + registrationDTO.getEmail());
        }

        if (!IdValidator.isValid(registrationDTO.getGovId())) {
            throw new IllegalArgumentException("Invalid Israeli ID number");
        }

        User user = userMapper.toEntity(registrationDTO);
        user.setRole(Role.STUDENT);
        user.setPasswordHash(passwordEncoder.encode(registrationDTO.getPassword()));

        User saved = userRepository.save(user);
        return userMapper.toResponseDTO(saved);
    }

    @Transactional
    @CachePut(value = "user_details", key = "#govId") // Updates cache directly
    public UserResponseDTO updateStudentDetails(String govId, StudentUpdateDTO updateDTO) {
        User user = userRepository.findById(govId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "Gov Id", govId));

        // Update fields only if provided and not empty
        if (updateDTO.getFirstName() != null && !updateDTO.getFirstName().isBlank()) {
            user.setFirstName(updateDTO.getFirstName());
        }
        if (updateDTO.getLastName() != null && !updateDTO.getLastName().isBlank()) {
            user.setLastName(updateDTO.getLastName());
        }
        if (updateDTO.getEmail() != null && !updateDTO.getEmail().isBlank()) {
            // Check if new email is already taken by another user
            if (!user.getEmail().equals(updateDTO.getEmail()) && userRepository.existsByEmail(updateDTO.getEmail())) {
                throw new InvalidOperationException("Email already in use");
            }
            user.setEmail(updateDTO.getEmail());
        }

        // Update password only if new password provided
        if (updateDTO.getPassword() != null && !updateDTO.getPassword().isBlank()) {
            user.setPasswordHash(passwordEncoder.encode(updateDTO.getPassword()));
        }

        User updatedUser = userRepository.save(user);
        return userMapper.toResponseDTO(updatedUser);
    }

    @Transactional
    @Cacheable(value = "user_details", key = "#govId")
    public UserResponseDTO getUserDetails(String govId) {
        User user = userRepository.findById(govId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "Gov Id", govId));
        return userMapper.toResponseDTO(user);
    }
}
