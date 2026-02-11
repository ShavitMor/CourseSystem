package com.shavit.course_registration_system.config;


import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@Configuration
@EnableJpaAuditing // This switch enables the magic of automatic timestamps
public class JpaConfig {
}