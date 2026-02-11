package com.shavit.course_registration_system.service;

import com.shavit.course_registration_system.dto.request.LoginRequest;
import com.shavit.course_registration_system.dto.response.AuthResponse;
import com.shavit.course_registration_system.model.User;
import com.shavit.course_registration_system.repository.UserRepository;
import com.shavit.course_registration_system.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import com.shavit.course_registration_system.utils.IdValidator;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

    public AuthResponse login(LoginRequest request) {

        if (!IdValidator.isValid(request.getGovId())) {
            throw new IllegalArgumentException("Invalid Israeli ID number");
        }

        // 1. Authenticate the user (Spring Security handles password check automatically here)
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getGovId(),
                        request.getPassword()
                )
        );

        // 2. If we got here, authentication passed. Fetch user to generate token.
        User user = userRepository.findById(request.getGovId())
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));

        // 3. Generate JWT Token
        String jwtToken = jwtService.generateToken(user);

        // 4. Return response
        return AuthResponse.builder()
                .token(jwtToken)
                .firstName(user.getFirstName())
                .build();
    }
}