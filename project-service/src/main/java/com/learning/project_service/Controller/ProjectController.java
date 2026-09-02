package com.learning.project_service.Controller;


import com.learning.project_service.Dto.PagedResponse;
import com.learning.project_service.Dto.ProjectFilterDto;
import com.learning.project_service.Dto.ProjectRequestDto;
import com.learning.project_service.Dto.ProjectResponseDto;
import com.learning.project_service.Service.ProjectService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/projects")
@RequiredArgsConstructor
@Tag(name = "Project API")
public class ProjectController
{
    private final ProjectService projectService;

    @PostMapping
    @Operation(summary = "Create Project")
    public ResponseEntity<ProjectResponseDto> createProject(@Valid @RequestBody ProjectRequestDto projectRequestDto)
    {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(projectService
                        .createProject(projectRequestDto));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get project by ID (no tasks)")
    public ResponseEntity<ProjectResponseDto> getProjectById(@PathVariable Long id) {
        return ResponseEntity.ok(projectService.getProjectById(id));
    }

    // This endpoint demonstrates OpenFeign + Resilience 4j
    // Call this when task-service is UP → tasks returned
    // Call this when task-service is DOWN → fallback triggered
    @GetMapping("/{id}/with-tasks")
    @Operation(summary = "Get project with tasks (OpenFeign + Circuit Breaker)")
    public ResponseEntity<ProjectResponseDto> getProjectWithTasks(@PathVariable Long id)
    {
        return ResponseEntity.ok(projectService.getProjectWithTasks(id));
    }

    // NEW — Resilience4j endpoint
    @GetMapping("/{id}/with-tasks-resilience")
    @Operation(
            summary = "Get project with tasks — Resilience4j handles failure",
            description = "Stop task-service and call this endpoint to see: " +
                    "Retry (3 attempts) → Circuit Breaker → Fallback in action"
    )
    public ResponseEntity<ProjectResponseDto> getProjectWithTasksResilience(
            @PathVariable Long id) {
        return ResponseEntity.ok(projectService.getProjectWithTasksResilience(id));
    }

//    @GetMapping
//    @Operation(summary = "Get all projects")
//    public ResponseEntity<List<ProjectResponseDto>> getAllProjects()
//    {
//        return ResponseEntity.ok(projectService.getAllProjects());
//    }

    // Paginated + Sorted
    // GET /api/projects?page=0&size=5&sortBy=projectName&sortDir=asc
    @GetMapping
    // @Operation - provides description of API endpoint in Swagger UI
    @Operation(summary = "Get all projects with Pagination and Sorting")
    // Return HTTP response whose body contains paginated collection of ProjectResponseDto
    public ResponseEntity<PagedResponse<ProjectResponseDto>> getAllProjects(     // ResponseEntity - returns HTTP status and body
            // @RequestParam - Take parameter from URL and put its value into this Java variable.
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir)
    {

        return ResponseEntity.ok(
                projectService.getAllProjects(page, size, sortBy, sortDir));
    }


    // Paginated + Sorted + Filtered
    // GET /api/projects/filter?status=ACTIVE&projectName=launch&page=0&size=5
    @GetMapping("/filter")
    @Operation(summary = "Get projects with Filtering + Pagination + Sorting")
    public ResponseEntity<PagedResponse<ProjectResponseDto>> getProjectsWithFilter(

            @RequestParam(required = false) String projectName,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir) {

        ProjectFilterDto filterDto = ProjectFilterDto.builder()
                .projectName(projectName)
                .status(status)
                .page(page)
                .size(size)
                .sortBy(sortBy)
                .sortDir(sortDir)
                .build();

        return ResponseEntity.ok(projectService.getProjectsWithFilter(filterDto));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update project")
    public ResponseEntity<ProjectResponseDto> updateProject(
            @PathVariable Long id,
            @Valid @RequestBody ProjectRequestDto requestDto)
    {
        return ResponseEntity.ok(projectService.updateProject(id, requestDto));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete project")
    public ResponseEntity<Void> deleteProject(@PathVariable Long id)
    {
        projectService.deleteProject(id);
        return ResponseEntity.noContent().build();
    }

}
