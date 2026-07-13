// Output: DepartmentResponseDto (data returned to the client)

package com.learning.department_service.Dto;

import lombok.*;

@Getter     // Read-only getters for all fields
@Setter     // Write-only setters for all fields
@NoArgsConstructor      // Creates constructor with all fields.
@AllArgsConstructor      // Creates default no-argument constructor.
@Builder    // Enables fluent API for object creation.

public class DepartmentResponseDto
{
    private Long id;
    private String departmentCode;
    private String departmentName;
    private String location;
}
