package com.shavit.course_registration_system.config;

import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeIn;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityScheme;

@Configuration
@OpenAPIDefinition(
        info = @Info(
                contact = @Contact(
                        name = "Shavit Mor",
                        email = "shavitc@post.bgu.ac.il"
                ),
                description = "OpenAPI documentation for Course Registration System",
                title = "Course Registration API",
                version = "1.0"
        ),
        // This tells Swagger to apply this security by default on all requests
        security = {
                @SecurityRequirement(name = "bearerAuth")
        }
)
// Here we define how the token looks (Bearer Token JWT)
@SecurityScheme(
        name = "bearerAuth",
        description = "JWT auth description",
        scheme = "bearer",
        type = SecuritySchemeType.HTTP,
        bearerFormat = "JWT",
        in = SecuritySchemeIn.HEADER
)
public class OpenApiConfig {
}