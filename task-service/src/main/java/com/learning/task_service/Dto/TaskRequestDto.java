// Input: TaskRequestDto (data sent by the client)

package com.learning.task_service.Dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter     // Read-only getters for all fields
@Setter     // Write-only setters for all fields
@NoArgsConstructor      // Creates constructor with all fields.
@AllArgsConstructor      // Creates default no-argument constructor.
@Builder    // Enables fluent API for object creation.
public class TaskRequestDto
{

    @NotBlank(message = "Task name is required")
    private String taskName;

    private String description;

    @NotBlank(message = "Status is required")
    private String status;

    @NotNull(message = "Project ID is required")
    private Long projectId;

}
