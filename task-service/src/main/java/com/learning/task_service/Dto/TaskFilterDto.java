package com.learning.task_service.Dto;

// All filter criteria bundled in one object
// Client sends these as query parameters
// GET /api/tasks?status=TODO&projectId=1&taskName=fix

import lombok.*;

@Getter     // Read-only getters for all fields
@Setter     // Write-only setters for all fields
@NoArgsConstructor      // Creates constructor with all fields.
@AllArgsConstructor      // Creates default no-argument constructor.
@Builder    // Enables fluent API for object creation.
public class TaskFilterDto
{
    private String taskName;        // filter by name (partial match)
    private String status;          // filter by status: TODO, IN_PROGRESS, DONE
    private Long projectId;         // filter by project

    // Pagination
    private int page = 0;           // default page 0
    private int size = 10;          // default 10 per page

    // Sorting
    private String sortBy = "id";           // default sort by id
    private String sortDir = "asc";         // default ascending

}
