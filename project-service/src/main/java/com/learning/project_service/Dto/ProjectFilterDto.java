package com.learning.project_service.Dto;


import lombok.*;

@Getter     // Read-only getters for all fields
@Setter     // Write-only setters for all fields
@NoArgsConstructor      // Creates constructor with all fields.
@AllArgsConstructor      // Creates default no-argument constructor.
@Builder    // Enables fluent API for object creation.
public class ProjectFilterDto
{

    private String projectName;     // partial match filter
    private String status;          // PLANNING, ACTIVE, COMPLETED

    // Pagination
    private int page = 0;           // default page 0
    private int size = 10;          // default 10 per page

    // Sorting
    private String sortBy = "id";       // default sort by id
    private String sortDir = "asc";     // default ascending

}
