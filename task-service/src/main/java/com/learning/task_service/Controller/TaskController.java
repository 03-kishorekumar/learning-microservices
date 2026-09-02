package com.learning.task_service.Controller;


import com.learning.task_service.Dto.PagedResponse;
import com.learning.task_service.Dto.TaskFilterDto;
import com.learning.task_service.Dto.TaskRequestDto;
import com.learning.task_service.Dto.TaskResponseDto;
import com.learning.task_service.Service.TaskService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;


@RestController
@RequestMapping("/api/tasks")
@RequiredArgsConstructor
@Tag(name = "Task API",description = "Task management with Pagination, Sorting, Filtering")
public class TaskController
{
    private final TaskService taskService;

    @PostMapping
    @Operation(summary = "Create task")
    public ResponseEntity<TaskResponseDto> createTask(@Valid @RequestBody TaskRequestDto requestDto)
    {
        return  ResponseEntity.status(HttpStatus.CREATED)
                .body(taskService.createTask(requestDto));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get task by ID")
    public ResponseEntity<TaskResponseDto> getTaskById(@PathVariable Long id)
    {
        return ResponseEntity.ok(taskService.getTaskById(id));
    }

//    @GetMapping
//    @Operation(summary = "Get all tasks")
//    public ResponseEntity<List<TaskResponseDto>> getAllTasks()
//    {
//        return ResponseEntity.ok(taskService.getAllTasks());
//    }


    // Paginated + Sorted endpoint
    // GET /api/tasks?page=0&size=5&sortBy=taskName&sortDir=asc
    @GetMapping
    // @Operation - provides description of API endpoint in Swagger UI
    @Operation(summary = "Get all tasks with Pagination and Sorting")
    // Return HTTP response whose body contains paginated collection of TaskResponseDto.
    public ResponseEntity<PagedResponse<TaskResponseDto>> getAllTasks(  // ResponseEntity - returns HTTP status and body
            // @Parameter - provides description of request parameter in Swagger UI
            @Parameter(description = "Page number (0-based)", example = "0")
            // @RequestParam - Take parameter from URL and put its value into this Java variable.
            @RequestParam(defaultValue = "0") int page,

            @Parameter(description = "Number of records per page", example = "10")
            @RequestParam(defaultValue = "10") int size,

            @Parameter(description = "Field to sort by", example = "taskName")
            @RequestParam(defaultValue = "id") String sortBy,

            @Parameter(description = "Sort direction: asc or desc", example = "asc")
            @RequestParam(defaultValue = "asc") String sortDir)
    {

        return ResponseEntity.ok(taskService.getAllTasks(page, size, sortBy, sortDir));
    }


    // Paginated + Sorted + Filtered endpoint
    // GET /api/tasks/filter?status=TODO&projectId=1&page=0&size=5
    // GET /api/tasks/filter?taskName=fix&sortBy=status&sortDir=desc
    // GET /api/tasks/filter?status=IN_PROGRESS&sortBy=taskName&sortDir=asc&page=0&size=3
    @GetMapping("/filter")
    // @Operation - provides description of API endpoint in Swagger UI
    @Operation(summary = "Get tasks with Filtering + Pagination + Sorting")
    // Return HTTP response whose body contains paginated collection of TaskResponseDto.
    public ResponseEntity<PagedResponse<TaskResponseDto>> getTasksWithFilter(   // ResponseEntity - returns HTTP status and body

            // @Parameter - provides description of request parameter in Swagger UI
            @Parameter(description = "Filter by task name (partial match)")
            // @RequestParam - Take parameter from URL and put its value into this Java variable.
            @RequestParam(required = false) String taskName,

            @Parameter(description = "Filter by status: TODO, IN_PROGRESS, DONE")
            @RequestParam(required = false) String status,

            @Parameter(description = "Filter by project ID")
            @RequestParam(required = false) Long projectId,

            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir)
    {
        TaskFilterDto filterDto = TaskFilterDto.builder()
                .taskName(taskName)
                .status(status)
                .projectId(projectId)
                .page(page)
                .size(size)
                .sortBy(sortBy)
                .sortDir(sortDir)
                .build();

        return ResponseEntity.ok(taskService.getTasksWithFilter(filterDto));
    }

    // This endpoint is what project-service calls via OpenFeign
    @GetMapping("/project/{projectId}")
    @Operation(summary = "Get tasks by project ID")
    public ResponseEntity<List<TaskResponseDto>> getTasksByProject(
            @PathVariable Long projectId)
    {
        return ResponseEntity.ok(taskService.getTasksByProjectId(projectId));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update task")
    public ResponseEntity<TaskResponseDto> updateTask(
            @PathVariable Long id,
            @Valid @RequestBody TaskRequestDto requestDto)
    {
        return ResponseEntity.ok(taskService.updateTask(id, requestDto));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete task")
    public ResponseEntity<Void> deleteTask(@PathVariable Long id)
    {
        taskService.deleteTask(id);
        return ResponseEntity.noContent().build();
    }

}


//                  GET /api/tasks
//                       │
//                       ▼
//                  TaskController
//                       │
//             ┌─────────┴─────────┐
//             │                   │
//          Pagination             Filters
//          page/size           taskName/status/
//          sortBy/sortDir         projectId
//             │                   │
//             └─────────┬─────────┘
//                       ▼
//                  TaskService
//                       │
//                       ▼
//                 TaskSpecification
//                       │
//                       ▼
//                  TaskRepository
//                       │
//                       ▼
//                     MySQL
//                       │
//                       ▼
//                  Page<Task>
//                       │
//                       ▼
//          PagedResponse<TaskResponseDto>
//                       │
//                       ▼
//                     200 OK
