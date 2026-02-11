package com.shavit.course_registration_system.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final UserDetailsService userDetailsService;

    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain
    ) throws ServletException, IOException {


        // 1. Check if Authorization header exists and starts with "Bearer "
        final String authHeader = request.getHeader("Authorization");
        final String jwt;
        final String userGovId;

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }


        // 2. Extract Token and User ID
        jwt = authHeader.substring(7); // Cut "Bearer "
        userGovId = jwtService.extractUsername(jwt);

        // 3. If user is not authenticated yet in this context
        if (userGovId != null && SecurityContextHolder.getContext().getAuthentication() == null) {

            // Load user details from DB
            UserDetails userDetails = this.userDetailsService.loadUserByUsername(userGovId);

            // 4. Validate Token
            if (jwtService.isTokenValid(jwt, userDetails)) {

                // Create Authentication Object
                UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
                        userDetails,
                        null,
                        userDetails.getAuthorities()
                );

                authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

                // 5. Update Security Context (Official Login)
                SecurityContextHolder.getContext().setAuthentication(authToken);
            }
        }

        // Continue the chain
        filterChain.doFilter(request, response);
    }
}