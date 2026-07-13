package com.learning.employee_service.Dto;


import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Getter     // Read-only getters for all fields
@Setter     // Write-only setters for all fields
@NoArgsConstructor      // Creates constructor with all fields.
@AllArgsConstructor      // Creates default no-argument constructor.
@Builder    // Enables fluent API for object creation.
public class EmployeeRequestDto
{
    @NotBlank(message = "First name is required")
    private String firstName;

    @NotBlank(message = "Last name is required")
    private String lastName;

    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email format")
    private String email;

    private String jobTitle;

    @NotBlank(message = "Department code is required")
    private String departmentCode;

}
