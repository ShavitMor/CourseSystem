package com.shavit.course_registration_system.mapper;

// Note: Import the new DTOs
import com.shavit.course_registration_system.dto.request.CourseRequestDTO;
import com.shavit.course_registration_system.dto.response.CourseResponseDTO;
import com.shavit.course_registration_system.model.Course;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface CourseMapper {

    CourseResponseDTO toResponseDTO(Course course);

    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    Course toEntity(CourseRequestDTO dto);
}