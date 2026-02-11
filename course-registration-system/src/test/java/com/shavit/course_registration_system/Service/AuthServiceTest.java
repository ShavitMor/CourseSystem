package com.shavit.course_registration_system.Service;


import java.util.Optional;

import org.junit.jupiter.api.AfterEach;
import static org.junit.jupiter.api.Assertions.assertEquals;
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
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;

import com.shavit.course_registration_system.dto.request.LoginRequest;
import com.shavit.course_registration_system.dto.response.AuthResponse;
import com.shavit.course_registration_system.model.User;
import com.shavit.course_registration_system.repository.UserRepository;
import com.shavit.course_registration_system.security.JwtService;
import com.shavit.course_registration_system.service.AuthService;
import com.shavit.course_registration_system.utils.IdValidator;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private JwtService jwtService;
    @Mock
    private AuthenticationManager authenticationManager;

    @InjectMocks
    private AuthService authService;

    private MockedStatic<IdValidator> idValidatorMock;

    @BeforeEach
    void setUp() {
        idValidatorMock = mockStatic(IdValidator.class);
    }

    @AfterEach
    void tearDown() {
        idValidatorMock.close();
    }

    @Test
    @DisplayName("Login: Success flow returns Token")
    void login_Success() {
        // Given
        LoginRequest request = new LoginRequest();
        request.setGovId("123456789");
        request.setPassword("password");

        User user = new User();
        user.setGovId("123456789");
        user.setFirstName("Shavit");

        idValidatorMock.when(() -> IdValidator.isValid("123456789")).thenReturn(true);

        // 2. Mock AuthenticationManager to succeed
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(null);

        // 3. Mock User retrieval
        when(userRepository.findById("123456789")).thenReturn(Optional.of(user));

        // 4. Mock JWT generation
        when(jwtService.generateToken(user)).thenReturn("fake-jwt-token");

        // When
        AuthResponse response = authService.login(request);

        // Then
        assertNotNull(response);
        assertEquals("fake-jwt-token", response.getToken());
        assertEquals("Shavit", response.getFirstName());
    }

    @Test
    @DisplayName("Login: Should fail if ID is invalid format")
    void login_InvalidIdFormat_ThrowsException() {
        LoginRequest request = new LoginRequest();
        request.setGovId("invalid-id");

        // Mock Validator to fail
        idValidatorMock.when(() -> IdValidator.isValid("invalid-id")).thenReturn(false);

        assertThrows(IllegalArgumentException.class, () -> authService.login(request));

        // Verify authentication was never called
        verify(authenticationManager, never()).authenticate(any());
    }

}