package com.shavit.course_registration_system.repository;


import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.shavit.course_registration_system.model.User;

@Repository
public interface UserRepository extends JpaRepository<User, String> {

    // Check if already exists (for registration validation)
    boolean existsByGovId(String govId);

    // Check if email is taken
    boolean existsByEmail(String email);}