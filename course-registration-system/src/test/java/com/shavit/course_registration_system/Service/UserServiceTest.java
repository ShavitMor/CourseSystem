package com.shavit.course_registration_system.Service;

import java.util.Optional;

import com.shavit.course_registration_system.exception.ResourceAlreadyExistsException;
import org.junit.jupiter.api.AfterEach;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.shavit.course_registration_system.dto.request.StudentUpdateDTO;
import com.shavit.course_registration_system.dto.request.UserRegistrationDTO;
import com.shavit.course_registration_system.dto.response.UserResponseDTO;
import com.shavit.course_registration_system.exception.InvalidOperationException;
import com.shavit.course_registration_system.exception.ResourceNotFoundException;
import com.shavit.course_registration_system.mapper.UserMapper;
import com.shavit.course_registration_system.model.User;
import com.shavit.course_registration_system.repository.UserRepository;
import com.shavit.course_registration_system.service.UserService;
import com.shavit.course_registration_system.utils.IdValidator;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private UserMapper userMapper;
    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserService userService;

    private MockedStatic<IdValidator> idValidatorMock;

    @BeforeEach
    void setUp() {
        idValidatorMock = mockStatic(IdValidator.class);
        idValidatorMock.when(() -> IdValidator.isValid(anyString())).thenReturn(true);
    }

    @AfterEach
    void tearDown() {
        idValidatorMock.close();
    }



    @Test
    @DisplayName("Register: Success flow")
    void registerStudent_Success() {
        // Given
        UserRegistrationDTO request = new UserRegistrationDTO();
        request.setGovId("123456789");
        request.setEmail("test@email.com");
        request.setPassword("pass123");

        when(userRepository.existsByGovId(request.getGovId())).thenReturn(false);
        when(userRepository.existsByEmail(request.getEmail())).thenReturn(false);
        when(passwordEncoder.encode(request.getPassword())).thenReturn("encodedPass");

        User userEntity = new User();
        when(userMapper.toEntity(request)).thenReturn(userEntity);
        when(userRepository.save(any(User.class))).thenReturn(userEntity);
        when(userMapper.toResponseDTO(userEntity)).thenReturn(new UserResponseDTO());

        // When
        UserResponseDTO response = userService.registerStudent(request);

        // Then
        assertNotNull(response);
        verify(userRepository).save(any(User.class));
        verify(passwordEncoder).encode("pass123"); // Verify password was encoded
    }

    @Test
    @DisplayName("Register: Fail if GovId exists")
    void registerStudent_DuplicateId_ThrowsException() {
        UserRegistrationDTO request = new UserRegistrationDTO();
        request.setGovId("123456789");

        when(userRepository.existsByGovId(request.getGovId())).thenReturn(true);

        assertThrows(ResourceAlreadyExistsException.class, () -> userService.registerStudent(request));
        verify(userRepository, never()).save(any());
    }

    @Test
    @DisplayName("Update: Success update name and email (valid)")
    void updateStudentDetails_Success() {
        // Given
        String govId = "123456789";
        StudentUpdateDTO updateDTO = new StudentUpdateDTO();
        updateDTO.setFirstName("NewName");
        updateDTO.setEmail("new@email.com");

        User existingUser = new User();
        existingUser.setGovId(govId);
        existingUser.setEmail("old@email.com");

        when(userRepository.findById(govId)).thenReturn(Optional.of(existingUser));
        // Check that new email is not taken
        when(userRepository.existsByEmail("new@email.com")).thenReturn(false);

        when(userRepository.save(existingUser)).thenReturn(existingUser);
        when(userMapper.toResponseDTO(existingUser)).thenReturn(new UserResponseDTO());

        // When
        userService.updateStudentDetails(govId, updateDTO);

        // Then
        assertEquals("NewName", existingUser.getFirstName());
        assertEquals("new@email.com", existingUser.getEmail());
        verify(userRepository).save(existingUser);
    }

    @Test
    @DisplayName("Update: Fail if trying to take an existing email")
    void updateStudentDetails_EmailTaken_ThrowsException() {
        // Given
        String govId = "123456789";
        StudentUpdateDTO updateDTO = new StudentUpdateDTO();
        updateDTO.setEmail("taken@email.com");

        User existingUser = new User();
        existingUser.setEmail("my@email.com"); // Current email

        when(userRepository.findById(govId)).thenReturn(Optional.of(existingUser));
        when(userRepository.existsByEmail("taken@email.com")).thenReturn(true); // New email is taken

        // When & Then
        assertThrows(InvalidOperationException.class, () ->
                userService.updateStudentDetails(govId, updateDTO)
        );

        // Verify email was not changed
        assertNotEquals("taken@email.com", existingUser.getEmail());
    }

    @Test
    @DisplayName("Update: Password should be encoded if provided")
    void updateStudentDetails_PasswordChange() {
        // Given
        String govId = "123456789";
        StudentUpdateDTO updateDTO = new StudentUpdateDTO();
        updateDTO.setPassword("newSecret123");

        User existingUser = new User();
        when(userRepository.findById(govId)).thenReturn(Optional.of(existingUser));
        when(passwordEncoder.encode("newSecret123")).thenReturn("encodedNewSecret");
        when(userRepository.save(existingUser)).thenReturn(existingUser);
        when(userMapper.toResponseDTO(any())).thenReturn(new UserResponseDTO());

        // When
        userService.updateStudentDetails(govId, updateDTO);

        // Then
        assertEquals("encodedNewSecret", existingUser.getPasswordHash());
    }


    @Test
    void getUserDetails_NotFound_ThrowsException() {
        when(userRepository.findById("999")).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> userService.getUserDetails("999"));
    }
}