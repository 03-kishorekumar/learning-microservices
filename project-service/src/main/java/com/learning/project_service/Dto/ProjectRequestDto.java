package com.learning.project_service.Dto;


import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Getter     // Read-only getters for all fields
@Setter     // Write-only setters for all fields
@NoArgsConstructor      // Creates constructor with all fields.
@AllArgsConstructor      // Creates default no-argument constructor.
@Builder    // Enables fluent API for object creation.
public class ProjectRequestDto
{

    @NotBlank(message = "Project name is required")
    private String projectName;

    private String description;

    @NotBlank(message = "Status is required")
    private String status;

}
