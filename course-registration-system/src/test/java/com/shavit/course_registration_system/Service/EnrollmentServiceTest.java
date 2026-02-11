package com.shavit.course_registration_system.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.mockito.ArgumentMatchers.any;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;

import com.shavit.course_registration_system.dto.request.EnrollmentRequestDTO;
import com.shavit.course_registration_system.dto.response.EnrollmentResponseDTO;
import com.shavit.course_registration_system.exception.InvalidOperationException;
import com.shavit.course_registration_system.exception.ResourceAlreadyExistsException;
import com.shavit.course_registration_system.mapper.EnrollmentMapper;
import com.shavit.course_registration_system.model.Course;
import com.shavit.course_registration_system.model.Enrollment;
import com.shavit.course_registration_system.model.User;
import com.shavit.course_registration_system.repository.CourseRepository;
import com.shavit.course_registration_system.repository.EnrollmentRepository;
import com.shavit.course_registration_system.repository.UserRepository;
import com.shavit.course_registration_system.service.EnrollmentService;

@ExtendWith(MockitoExtension.class)
class EnrollmentServiceTest {

    @Mock
    private EnrollmentRepository enrollmentRepository;
    @Mock
    private CourseRepository courseRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private EnrollmentMapper enrollmentMapper;

    @InjectMocks
    private EnrollmentService enrollmentService;


    @Test
    @DisplayName("Success: Should enroll student when data is valid and not duplicate")
    void enrollStudent_Success() {
        // 1. GIVEN - Prepare test data
        String govId = "123456789";
        String courseNum = "C-101";

        // Create request
        EnrollmentRequestDTO request = new EnrollmentRequestDTO();
        request.setCourseNumber(courseNum);

        // Create mock entities
        User mockUser = new User();
        mockUser.setGovId(govId);

        Course mockCourse = new Course();
        mockCourse.setCourseNumber(courseNum);
        mockCourse.setName("Intro to Java");

        // Configure mock behavior
        when(courseRepository.findById(courseNum)).thenReturn(Optional.of(mockCourse));
        when(userRepository.findById(govId)).thenReturn(Optional.of(mockUser));
        when(enrollmentRepository.existsByUser_GovIdAndCourse_CourseNumber(govId, courseNum)).thenReturn(false);

        // Simulate save operation
        Enrollment savedEnrollment = new Enrollment(); // Object returned from DB
        when(enrollmentRepository.save(any(Enrollment.class))).thenReturn(savedEnrollment);

        // Simulate response mapping
        EnrollmentResponseDTO expectedResponse = new EnrollmentResponseDTO();
        expectedResponse.setCourseNumber(courseNum);
        when(enrollmentMapper.toResponseDTO(savedEnrollment)).thenReturn(expectedResponse);

        // 2. WHEN - Execute action
        EnrollmentResponseDTO result = enrollmentService.enrollStudent(govId, request);

        // 3. THEN - Validate results
        assertNotNull(result);
        assertEquals(courseNum, result.getCourseNumber());

        // Verify save was called exactly once
        verify(enrollmentRepository, times(1)).save(any(Enrollment.class));
    }

    @Test
    @DisplayName("Failure: Should throw exception when student is already enrolled")
    void enrollStudent_Duplicate_ThrowsException() {
        // 1. GIVEN
        String govId = "123456789";
        String courseNum = "C-101";
        EnrollmentRequestDTO request = new EnrollmentRequestDTO();
        request.setCourseNumber(courseNum);

        when(courseRepository.findById(courseNum)).thenReturn(Optional.of(new Course()));
        when(userRepository.findById(govId)).thenReturn(Optional.of(new User()));

        // Simulate that student is already enrolled
        when(enrollmentRepository.existsByUser_GovIdAndCourse_CourseNumber(govId, courseNum)).thenReturn(true);

        // 2. & 3. WHEN & THEN
        assertThrows(ResourceAlreadyExistsException.class, () -> {
            enrollmentService.enrollStudent(govId, request);
        });

        // Verify no save was attempted
        verify(enrollmentRepository, never()).save(any());
    }


    @Test
    @DisplayName("Success: Should return list of enrollments")
    void getStudentEnrollments_ReturnsList() {
        // 1. GIVEN
        String govId = "123456789";

        // Mock list from DB
        List<Enrollment> mockEnrollments = List.of(new Enrollment(), new Enrollment());

        when(enrollmentRepository.findByUser_GovId(govId)).thenReturn(mockEnrollments);
        when(enrollmentMapper.toResponseDTO(any(Enrollment.class))).thenReturn(new EnrollmentResponseDTO());

        // 2. WHEN
        List<EnrollmentResponseDTO> result = enrollmentService.getStudentEnrollments(govId);

        // 3. THEN
        assertNotNull(result);
        assertEquals(2, result.size());
        verify(enrollmentRepository).findByUser_GovId(govId);
    }

    @Test
    @DisplayName("Success: Should cancel enrollment if course hasn't started yet")
    void cancelEnrollment_Success_FutureDate() {
        // 1. GIVEN
        String govId = "123456789";
        String courseNum = "C-101";

        Course futureCourse = new Course();
        futureCourse.setCourseNumber(courseNum);
        // Future date (tomorrow)
        futureCourse.setStartDate(LocalDate.now().plusDays(1));

        Enrollment enrollmentToDelete = new Enrollment();

        when(courseRepository.findById(courseNum)).thenReturn(Optional.of(futureCourse));
        when(enrollmentRepository.findByUser_GovIdAndCourse_CourseNumber(govId, courseNum))
                .thenReturn(Optional.of(enrollmentToDelete));

        // 2. WHEN
        enrollmentService.cancelEnrollment(govId, courseNum);

        // 3. THEN
        verify(enrollmentRepository, times(1)).delete(enrollmentToDelete);
    }

    @Test
    @DisplayName("Failure: Should throw exception if course already started (Today)")
    void cancelEnrollment_Failure_StartedToday() {
        // 1. GIVEN
        String govId = "123456789";
        String courseNum = "C-101";

        Course activeCourse = new Course();
        // Start date is today - cannot cancel!
        activeCourse.setStartDate(LocalDate.now());

        when(courseRepository.findById(courseNum)).thenReturn(Optional.of(activeCourse));

        // 2. & 3. WHEN & THEN
        assertThrows(InvalidOperationException.class, () -> {
            enrollmentService.cancelEnrollment(govId, courseNum);
        });

        // Verify no deletion was performed
        verify(enrollmentRepository, never()).delete(any());
    }

    @Test
    @DisplayName("Failure: Should throw exception if course started in the past")
    void cancelEnrollment_Failure_StartedPast() {
        // 1. GIVEN
        String govId = "123456789";
        String courseNum = "C-101";

        Course oldCourse = new Course();
        // Past date - cannot cancel
        oldCourse.setStartDate(LocalDate.now().minusDays(5));

        when(courseRepository.findById(courseNum)).thenReturn(Optional.of(oldCourse));

        // 2. & 3. WHEN & THEN
        assertThrows(InvalidOperationException.class, () -> {
            enrollmentService.cancelEnrollment(govId, courseNum);
        });

        verify(enrollmentRepository, never()).delete(any());
    }
}