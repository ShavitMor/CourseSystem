package com.shavit.course_registration_system.config;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.shavit.course_registration_system.model.Course;
import com.shavit.course_registration_system.model.Role;
import com.shavit.course_registration_system.model.User;
import com.shavit.course_registration_system.repository.CourseRepository;
import com.shavit.course_registration_system.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Configuration
@RequiredArgsConstructor
public class DataInitializer {

    private final UserRepository userRepository;
    private final CourseRepository courseRepository;
    private final PasswordEncoder passwordEncoder;

    @Bean
    public CommandLineRunner initAdminUser() {
        return args -> {
            // Check if admin exists, if not - create one
            String adminId = "000000000"; // Admin Gov ID
            if (!userRepository.existsByEmail("admin@college.com")) {
                User admin = new User();
                admin.setGovId(adminId);
                admin.setFirstName("Super");
                admin.setLastName("Admin");
                admin.setEmail("admin@college.com");
                admin.setPasswordHash(passwordEncoder.encode("admin123")); // Admin password
                admin.setRole(Role.ADMIN);

                userRepository.save(admin);
                System.out.println(">>> Admin user created: admin@college.com / admin123");
            }
        };
    }

    @Bean
    public CommandLineRunner initCourses() {
        return args -> {
            if (courseRepository.count() > 20) {
                System.out.println(">>> Courses already initialized, skipping...");
                return;
            }

            List<Course> courses = Arrays.asList(
                    createCourse("CS101", "Introduction to Computer Science", 2026, LocalDate.of(2026, 6, 1), LocalDate.of(2026, 9, 30)),
                    createCourse("CS102", "Data Structures and Algorithms", 2026, LocalDate.of(2026, 6, 1), LocalDate.of(2026, 9, 30)),
                    createCourse("CS201", "Object-Oriented Programming", 2026, LocalDate.of(2026, 6, 15), LocalDate.of(2026, 10, 15)),
                    createCourse("CS202", "Database Systems", 2026, LocalDate.of(2026, 6, 15), LocalDate.of(2026, 10, 15)),
                    createCourse("CS203", "Operating Systems", 2026, LocalDate.of(2026, 7, 1), LocalDate.of(2026, 10, 31)),
                    createCourse("CS301", "Software Engineering", 2026, LocalDate.of(2026, 9, 1), LocalDate.of(2026, 12, 31)),
                    createCourse("CS302", "Computer Networks", 2026, LocalDate.of(2026, 9, 1), LocalDate.of(2026, 12, 31)),
                    createCourse("CS303", "Web Development", 2026, LocalDate.of(2026, 9, 15), LocalDate.of(2027, 1, 15)),
                    createCourse("CS304", "Mobile Application Development", 2026, LocalDate.of(2026, 9, 15), LocalDate.of(2027, 1, 15)),
                    createCourse("CS401", "Machine Learning", 2026, LocalDate.of(2026, 10, 1), LocalDate.of(2027, 1, 31)),
                    createCourse("CS402", "Artificial Intelligence", 2026, LocalDate.of(2026, 10, 1), LocalDate.of(2027, 1, 31)),
                    createCourse("CS403", "Cloud Computing", 2026, LocalDate.of(2026, 10, 15), LocalDate.of(2027, 2, 15)),
                    createCourse("CS404", "Cybersecurity", 2026, LocalDate.of(2026, 10, 15), LocalDate.of(2027, 2, 15)),
                    createCourse("MATH101", "Calculus I", 2026, LocalDate.of(2026, 6, 1), LocalDate.of(2026, 9, 30)),
                    createCourse("MATH102", "Calculus II", 2026, LocalDate.of(2026, 6, 15), LocalDate.of(2026, 10, 15)),
                    createCourse("MATH201", "Linear Algebra", 2026, LocalDate.of(2026, 7, 1), LocalDate.of(2026, 10, 31)),
                    createCourse("MATH202", "Discrete Mathematics", 2026, LocalDate.of(2026, 9, 1), LocalDate.of(2026, 12, 31)),
                    createCourse("PHYS101", "Physics I", 2026, LocalDate.of(2026, 6, 1), LocalDate.of(2026, 9, 30)),
                    createCourse("PHYS102", "Physics II", 2026, LocalDate.of(2026, 9, 1), LocalDate.of(2026, 12, 31)),
                    createCourse("ENG101", "Technical English", 2026, LocalDate.of(2026, 6, 1), LocalDate.of(2026, 9, 30)),
                    createCourse("ENG201", "Academic Writing", 2026, LocalDate.of(2026, 9, 1), LocalDate.of(2026, 12, 31)),
                    createCourse("BUS101", "Introduction to Business", 2026, LocalDate.of(2026, 6, 15), LocalDate.of(2026, 10, 15)),
                    createCourse("BUS201", "Project Management", 2026, LocalDate.of(2026, 9, 15), LocalDate.of(2027, 1, 15)),
                    createCourse("CS205", "Computer Architecture", 2026, LocalDate.of(2026, 7, 15), LocalDate.of(2026, 11, 15)),
                    createCourse("CS305", "Compiler Design", 2026, LocalDate.of(2026, 10, 1), LocalDate.of(2027, 1, 31)),
                    createCourse("CS405", "Distributed Systems", 2026, LocalDate.of(2026, 11, 1), LocalDate.of(2027, 2, 28)),
                    createCourse("CS406", "Blockchain Technology", 2026, LocalDate.of(2026, 11, 1), LocalDate.of(2027, 2, 28)),
                    createCourse("CS407", "Internet of Things", 2026, LocalDate.of(2026, 11, 15), LocalDate.of(2027, 3, 15)),
                    createCourse("CS408", "Big Data Analytics", 2026, LocalDate.of(2026, 12, 1), LocalDate.of(2027, 3, 31)),
                    createCourse("CS409", "DevOps Practices", 2026, LocalDate.of(2026, 12, 1), LocalDate.of(2027, 3, 31))
            );

            courseRepository.saveAll(courses);
            System.out.println(">>> 30 courses created successfully");
        };
    }


    private Course createCourse(String courseNumber, String courseName, int academicYear,
                                LocalDate startDate, LocalDate endDate) {
        Course course = new Course();
        course.setCourseNumber(courseNumber);
        course.setName(courseName);
        course.setAcademicYear(academicYear);
        course.setStartDate(startDate);
        course.setEndDate(endDate);
        return course;
    }

}