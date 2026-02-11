package com.shavit.course_registration_system.repository.specification;

import java.time.LocalDate;

import com.shavit.course_registration_system.dto.request.CourseSearchDTO;
import org.springframework.data.jpa.domain.Specification;

import com.shavit.course_registration_system.model.Course;

public class CourseSpecifications {

    public static Specification<Course> withDynamicFilter(CourseSearchDTO courseSearchDTO) {
        return (root, query, criteriaBuilder) -> {
            // where 1=1
            Specification<Course> spec = (root1, query1, cb) -> cb.conjunction();

            // 1. Filter by course number (equal)
            if (courseSearchDTO.getCourseNumber() != null) {
                spec = spec.and((root1, query1, cb) -> cb.equal(root1.get("courseNumber"), courseSearchDTO.getCourseNumber()));
            }

            // 2. Filter by course name (LIKE - contains text, case insensitive)
            if (courseSearchDTO.getCourseName() != null && !courseSearchDTO.getCourseName().isBlank()) {
                spec = spec.and((root1, query1, cb) ->
                        cb.like(cb.lower(root1.get("name")), "%" + courseSearchDTO.getCourseName().toLowerCase() + "%"));
            }

            // 3. Filter by start date (greater than or equal to)
            if (courseSearchDTO.getStartDateFrom() != null) {
                spec = spec.and((root1, query1, cb) ->
                        cb.greaterThanOrEqualTo(root1.get("startDate"), courseSearchDTO.getStartDateFrom()));
            }

            return spec.toPredicate(root, query, criteriaBuilder);
        };
    }
}
