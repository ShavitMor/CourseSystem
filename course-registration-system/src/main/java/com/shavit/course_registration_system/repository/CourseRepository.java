package com.shavit.course_registration_system.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import com.shavit.course_registration_system.model.Course;

// Added JpaSpecificationExecutor
public interface CourseRepository extends JpaRepository<Course, String>, JpaSpecificationExecutor<Course> {

    //Check if course number exists (prevent duplicates on creation)
    boolean existsByCourseNumber(String courseNumber);

}