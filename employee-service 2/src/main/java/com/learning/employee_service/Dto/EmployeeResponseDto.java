package com.learning.employee_service.Dto;


import lombok.*;

@Getter     // Read-only getters for all fields
@Setter     // Write-only setters for all fields
@NoArgsConstructor      // Creates constructor with all fields.
@AllArgsConstructor      // Creates default no-argument constructor.
@Builder    // Enables fluent API for object creation.
public class EmployeeResponseDto
{
    private Long id;
    private String firstName;
    private String lastName;
    private String email;
    private String jobTitle;
    private String departmentCode;

    // Department details fetched from department-service via WebClient
    // This field is populated at runtime — not stored in employee_db
    private DepartmentResponseDto department;

}
