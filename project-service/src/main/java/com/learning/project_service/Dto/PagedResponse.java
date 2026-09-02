package com.learning.project_service.Dto;


import lombok.*;
import java.util.List;

// Standard paginated response wrapper
// Every paginated endpoint returns this structure
// Industry standard — client always knows exactly what page they are on and total available data

@Getter     // Read-only getters for all fields
@Setter     // Write-only setters for all fields
@NoArgsConstructor      // Creates constructor with all fields.
@AllArgsConstructor      // Creates default no-argument constructor.
@Builder    // Enables fluent API for object creation.
public class PagedResponse<T>
    // This is generic DTO used to return paginated API responses from Task Service
{
    private List<T> content;        // actual data for this page

    private int pageNumber;         // current page (0-based)
    private int pageSize;           // how many per page
    private long totalElements;     // total records in DB
    private int totalPages;         // total number of pages
    private boolean lastPage;       // is this the last page?
    private boolean firstPage;      // is this the first page?

}
