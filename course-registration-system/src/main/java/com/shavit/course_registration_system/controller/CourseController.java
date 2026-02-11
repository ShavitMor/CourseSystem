package com.shavit.course_registration_system.controller;

import java.time.LocalDate;

import com.shavit.course_registration_system.dto.request.CourseSearchDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.shavit.course_registration_system.dto.request.CourseRequestDTO;
import com.shavit.course_registration_system.dto.response.CourseResponseDTO;
import com.shavit.course_registration_system.service.CourseService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/courses")
@RequiredArgsConstructor
public class CourseController {

    private final CourseService courseService;

    @PostMapping
    public ResponseEntity<CourseResponseDTO> createCourse(@RequestBody @Valid CourseRequestDTO courseRequestDTO) {
        CourseResponseDTO newCourse = courseService.createCourse(courseRequestDTO);
        return new ResponseEntity<>(newCourse, HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<Page<CourseResponseDTO>> getAllCourses(
            @ModelAttribute CourseSearchDTO searchDTO,
            // Pageable comes automatically from URL: ?page=0&size=10&sort=startDate,desc
            Pageable pageable
    ) {
        Page<CourseResponseDTO> result = courseService.searchCourses(searchDTO, pageable);
        return ResponseEntity.ok(result);
    }

}