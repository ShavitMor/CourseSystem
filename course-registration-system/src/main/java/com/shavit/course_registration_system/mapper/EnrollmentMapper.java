package com.shavit.course_registration_system.mapper;

// Note the new imports
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import com.shavit.course_registration_system.dto.response.EnrollmentResponseDTO;
import com.shavit.course_registration_system.model.Enrollment;

@Mapper(componentModel = "spring")
public interface EnrollmentMapper {

    @Mapping(source = "course.courseNumber", target = "courseNumber")
    @Mapping(source = "course.name", target = "courseName")
    @Mapping(source = "course.startDate", target = "startDate")
    @Mapping(source = "course.endDate", target = "endDate")
    EnrollmentResponseDTO toResponseDTO(Enrollment enrollment);
}