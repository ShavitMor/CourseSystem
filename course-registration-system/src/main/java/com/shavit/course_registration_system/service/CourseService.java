package com.shavit.course_registration_system.service;

import java.time.LocalDate;

import com.shavit.course_registration_system.dto.request.CourseSearchDTO;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.shavit.course_registration_system.dto.request.CourseRequestDTO;
import com.shavit.course_registration_system.dto.response.CourseResponseDTO;
import com.shavit.course_registration_system.exception.ResourceAlreadyExistsException;
import com.shavit.course_registration_system.mapper.CourseMapper;
import com.shavit.course_registration_system.model.Course;
import com.shavit.course_registration_system.repository.CourseRepository;
import com.shavit.course_registration_system.repository.specification.CourseSpecifications;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CourseService {

    private final CourseRepository courseRepository;
    private final CourseMapper courseMapper;

    @Transactional
    @CacheEvict(value = "courses", allEntries = true) // Clear cache when data changes
    public CourseResponseDTO createCourse(CourseRequestDTO requestDTO) {

        // 1. Validation: Check if course number already exists
        if (courseRepository.existsByCourseNumber(requestDTO.getCourseNumber())) {
            throw new ResourceAlreadyExistsException("Course with this number already exists");
        }

        // 2. Map to Entity
        Course course = courseMapper.toEntity(requestDTO);

        // 3. Save to DB
        Course savedCourse = courseRepository.save(course);

        // 4. Return DTO
        return courseMapper.toResponseDTO(savedCourse);
    }


    @Transactional(readOnly = true)
    public Page<CourseResponseDTO> searchCourses(CourseSearchDTO courseSearchDTO, Pageable pageable) {

        Specification<Course> spec = CourseSpecifications.withDynamicFilter(courseSearchDTO);

        Page<Course> coursePage = courseRepository.findAll(spec, pageable);

        return coursePage.map(courseMapper::toResponseDTO);
    }
}