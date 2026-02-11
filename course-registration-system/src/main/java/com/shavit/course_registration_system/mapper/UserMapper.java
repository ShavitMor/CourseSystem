package com.shavit.course_registration_system.mapper;

import com.shavit.course_registration_system.dto.request.UserRegistrationDTO;
import com.shavit.course_registration_system.dto.response.UserResponseDTO;
import com.shavit.course_registration_system.model.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface UserMapper {

    UserResponseDTO toResponseDTO(User user);

    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "role", ignore = true)
    @Mapping(target = "passwordHash", ignore = true)
    User toEntity(UserRegistrationDTO dto);
}