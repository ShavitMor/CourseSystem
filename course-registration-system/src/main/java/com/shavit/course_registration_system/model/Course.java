package com.shavit.course_registration_system.model;

import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "courses", indexes = {
        // This composite index helps with both search and sorting
        @Index(name = "idx_course_search", columnList = "name, startDate")
})
@Data
//we dont want to include BaseEntity fields in equals and hashcode
@EqualsAndHashCode(callSuper = false)
@NoArgsConstructor
@AllArgsConstructor
public class Course extends BaseEntity {

    @Id // Primary Key is now the Course Number
    private String courseNumber;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private Integer academicYear;

    @Column(nullable = false)
    private LocalDate startDate;

    @Column(nullable = false)
    private LocalDate endDate;
}