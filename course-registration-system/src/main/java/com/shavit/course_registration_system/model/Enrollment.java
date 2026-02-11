package com.shavit.course_registration_system.model;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MapsId;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "enrollments")
@Data
//we dont want to include BaseEntity fields in equals and hashcode
@EqualsAndHashCode(callSuper = false)
@NoArgsConstructor
@AllArgsConstructor
public class Enrollment extends BaseEntity {

    @EmbeddedId // This is our composite key
    private EnrollmentId id;

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("userGovId") // Links userGovId field in key to this User object
    @JoinColumn(name = "user_gov_id") //takes the PK of User entity and name it user_gov_id in Enrollment
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("courseNumber") // Links courseNumber field in key to this Course object
    @JoinColumn(name = "course_number")
    private Course course;

    @Column
    private Integer grade;

    @Column(nullable = false)
    private LocalDateTime registrationDate;
}