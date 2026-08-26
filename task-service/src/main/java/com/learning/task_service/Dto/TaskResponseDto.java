// Output: TaskResponseDto (data returned to the client)

package com.learning.task_service.Dto;

import lombok.*;

@Getter     // Read-only getters for all fields
@Setter     // Write-only setters for all fields
@NoArgsConstructor      // Creates constructor with all fields.
@AllArgsConstructor      // Creates default no-argument constructor.
@Builder    // Enables fluent API for object creation.
public class TaskResponseDto
{
    private Long id;
    private String taskName;
    private String description;
    private String status;
    private Long projectId;
}
