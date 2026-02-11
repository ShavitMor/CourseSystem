package com.shavit.course_registration_system.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.shavit.course_registration_system.model.Enrollment;
import com.shavit.course_registration_system.model.EnrollmentId;

@Repository
public interface EnrollmentRepository extends JpaRepository<Enrollment, EnrollmentId> {

    // Search by separate identifiers (JPA knows how to decompose composite key in query)
    boolean existsByUser_GovIdAndCourse_CourseNumber(String userGovId, String courseNumber);

    Optional<Enrollment> findByUser_GovIdAndCourse_CourseNumber(String userGovId, String courseNumber);

    @EntityGraph(attributePaths = {"course"})
    List<Enrollment> findByUser_GovId(String userGovId);
}