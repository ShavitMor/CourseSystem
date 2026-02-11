package com.shavit.course_registration_system.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.shavit.course_registration_system.dto.request.EnrollmentRequestDTO;
import com.shavit.course_registration_system.dto.response.EnrollmentResponseDTO;
import com.shavit.course_registration_system.exception.InvalidOperationException;
import com.shavit.course_registration_system.exception.ResourceAlreadyExistsException;
import com.shavit.course_registration_system.exception.ResourceNotFoundException;
import com.shavit.course_registration_system.mapper.EnrollmentMapper;
import com.shavit.course_registration_system.model.Course;
import com.shavit.course_registration_system.model.Enrollment;
import com.shavit.course_registration_system.model.EnrollmentId;
import com.shavit.course_registration_system.model.User;
import com.shavit.course_registration_system.repository.CourseRepository;
import com.shavit.course_registration_system.repository.EnrollmentRepository;
import com.shavit.course_registration_system.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class EnrollmentService {

    private final EnrollmentRepository enrollmentRepository;
    private final CourseRepository courseRepository;
    private final UserRepository userRepository;
    private final EnrollmentMapper enrollmentMapper;

    @Transactional
    @CacheEvict(value = "student_courses", key = "#userGovId") // Clears cache
    public EnrollmentResponseDTO enrollStudent(String userGovId, EnrollmentRequestDTO requestDTO) {
        String courseNumber = requestDTO.getCourseNumber();

        // 1. Validation: Check if course exists
        Course course = courseRepository.findById(courseNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Course", "CourseNumber", courseNumber));

        // 2. Validation: Check if user exists (Should exist from Token, but good for safety)
        User user = userRepository.findById(userGovId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "GovId", userGovId));

        // 3. Validation: Check if already enrolled (Prevent duplicates)
        if (enrollmentRepository.existsByUser_GovIdAndCourse_CourseNumber(userGovId, courseNumber)) {
            throw new ResourceAlreadyExistsException("Student is already enrolled in this course");
        }

        // 4. Create Entity with Composite Key
        EnrollmentId id = new EnrollmentId(userGovId, courseNumber);

        Enrollment enrollment = new Enrollment();
        enrollment.setId(id);
        enrollment.setUser(user);
        enrollment.setCourse(course);
        enrollment.setRegistrationDate(LocalDateTime.now());
        enrollment.setGrade(null); // No grade yet

        // 5. Save
        Enrollment savedEnrollment = enrollmentRepository.save(enrollment);

        // 6. Return Response
        return enrollmentMapper.toResponseDTO(savedEnrollment);
    }

    // Get all enrollments for a specific student (For "My Courses" page)
    @Transactional(readOnly = true)
    @Cacheable(value = "student_courses", key = "#userGovId")
    public List<EnrollmentResponseDTO> getStudentEnrollments(String userGovId) {

        // Fetch all enrollments
        List<Enrollment> enrollments = enrollmentRepository.findByUser_GovId(userGovId);

        // Convert to DTO using Stream
        return enrollments.stream()
                .map(enrollmentMapper::toResponseDTO)
                .toList();
    }


    @Transactional
    @CacheEvict(value = "student_courses", key = "#govId") // Clears cache
    public void cancelEnrollment(String govId, String courseNum) {

        // 1. Fetch course
        Course course = courseRepository.findById(courseNum)
                .orElseThrow(() -> new ResourceNotFoundException("Course", "CourseNumber", courseNum));

        // 2. Check if course has already started
        if (course.getStartDate().isBefore(LocalDate.now()) || course.getStartDate().equals(LocalDate.now())) {
            throw new InvalidOperationException("Cannot cancel registration: Course has already started");
        }

        // 3. Find specific enrollment for this student and course
        Enrollment enrollment = enrollmentRepository.findByUser_GovIdAndCourse_CourseNumber(govId, courseNum)
                .orElseThrow(() -> new ResourceNotFoundException("Enrollment", "GovId and CourseNumber", govId + " & " + courseNum));

        // 4. Delete enrollment
        enrollmentRepository.delete(enrollment);
    }
}