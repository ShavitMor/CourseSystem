package com.shavit.course_registration_system.model;

import java.io.Serializable;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Embeddable // Tells JPA: "This class is part of another table"
@Data
@NoArgsConstructor
@AllArgsConstructor
public class EnrollmentId implements Serializable {

    @Column(name = "user_gov_id")
    private String userGovId;

    @Column(name = "course_number")
    private String courseNumber;
}