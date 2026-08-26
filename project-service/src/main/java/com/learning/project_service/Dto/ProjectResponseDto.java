package com.learning.project_service.Dto;

import lombok.*;
import java.util.List;

@Getter     // Read-only getters for all fields
@Setter     // Write-only setters for all fields
@NoArgsConstructor      // Creates constructor with all fields.
@AllArgsConstructor      // Creates default no-argument constructor.
@Builder    // Enables fluent API for object creation.
public class ProjectResponseDto
{

    private Long id;
    private String projectName;
    private String description;
    private String status;

    // Tasks fetched from task-service via OpenFeign
    private List<TaskResponseDto> tasks;

}
