package com.learning.employee_service.Entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "employee")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Employee
{
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String firstName;

    @Column(nullable = false)
    private String lastName;

    @Column(nullable = false, unique = true)
    private String email;

    private String jobTitle;

    // @ManyToOne — Many employees belong to One department
    // This column (department_code) is stored in employees table
    // as foreign key reference to departments table
    @Column(nullable = false)
    private String departmentCode;

}

// Why departmentCode instead of @ManyToOne @JoinColumn annotations: This is microservice architecture so cant implement this
// Eg: This is for monolith — same DB, same service and DO NOT use this in microservices with separate DBs
//@ManyToOne
//@JoinColumn(name = "department_id")
//private Department department;
