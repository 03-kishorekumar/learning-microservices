// ByDefault @Transactional ONLY rolls back on: RuntimeException and Error
// It does NOT roll back on checked exceptions (Exception, IOException etc.) unless tell it to

//  Client calls → TaskServiceImpl PROXY (Spring created)
//                      ↓
//        BEGIN TRANSACTION (Spring opens DB connection)
//                      ↓
//        YOUR actual method runs
//                      ↓
//        Success? → COMMIT   |   Exception? → ROLLBACK


package com.learning.project_service.Service;


import com.learning.project_service.Client.TaskClient;
import com.learning.project_service.Client.TaskResilienceClient;
import com.learning.project_service.Dto.*;
import com.learning.project_service.Entity.Project;
import com.learning.project_service.Exception.ProjectNotFoundException;
import com.learning.project_service.Repository.ProjectRepository;
import com.learning.project_service.Specification.ProjectSpecification;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.stream.Collectors;


@Service    // spring automatically creates object for this class
@RequiredArgsConstructor    // Automatically generates a constructor for all final fields.
@Slf4j      // Provides logging functionality
public class ProjectServiceImpl implements ProjectService
{
    private final ProjectRepository projectRepository;

    // OpenFeign client WITH fallback
    private final TaskClient taskClient;        // OpenFeign client injected

    // OpenFeign client WITHOUT fallback
    // Exceptions bubble up → Resilience 4j handles them
    private final TaskResilienceClient taskResilienceClient;

    // @Override means This method comes from the interface.
    // Compiler verifies that this method actually exists inside
    // If method name is wrong,compiler throws an error.
    @Override
    // if anything fails inside this method,entire DB operation is rolled back automatically
    // RuntimeException triggers automatic rollback
    @Transactional
    public ProjectResponseDto createProject(ProjectRequestDto requestDto)
    {
        log.info("Creating project: {}", requestDto.getProjectName());

        Project project = Project.builder()
                .projectName(requestDto.getProjectName())
                .description(requestDto.getDescription())
                .status(requestDto.getStatus())
                .build();

        return mapToDto(projectRepository.save(project), List.of());
    }

    // @Override means This method comes from the interface.
    // Compiler verifies that this method actually exists inside
    // If method name is wrong,compiler throws an error.
    @Override

    // @Transactional(readOnly = true) — tells JPA this is read operation
    // JPA skips dirty checking (change detection) — better performance for reads
    @Transactional(readOnly = true)
    public ProjectResponseDto getProjectById(Long id) {
        Project project = projectRepository.findById(id)
                .orElseThrow(() -> new ProjectNotFoundException(
                        "Project not found with id: " + id));
        return mapToDto(project, List.of());
    }

    // @CircuitBreaker — monitors failures if task-service fails too much → opens circuit
    // fallbackMethod called when circuit is open
    // @Retry — retries up to 3 times before triggering fallback

    // These two work together:
    // 1st call fails → Retry tries again (2nd attempt)
    // 2nd call fails → Retry tries again (3rd attempt)
    // 3rd call fails → CircuitBreaker records 3 failures
    // After 5 total failures → Circuit OPENS
    // All subsequent calls → fallback immediately (no retry)

    // @Override means This method comes from interface.
    // Compiler verifies that this method actually exists inside
    // If method name is wrong,compiler throws an error.
    @Override

    // @Transactional(readOnly = true) — tells JPA this is read operation
    // JPA skips dirty checking (change detection) — better performance for reads
    @Transactional(readOnly = true)
    // fallbackMethod - If protected operation fails according to circuit-breaker configuration, execute this fallback method.
    @CircuitBreaker(name = "taskServiceBreaker",fallbackMethod = "getProjectWithTasksFallback")
    @Retry(name = "taskServiceRetry")    // another Resilience 4j feature. // If call fails, retry it according to configured retry policy given in application.yml file
    public ProjectResponseDto getProjectWithTasks(Long id)
    {
        log.info("Fetching project with tasks for id: {}", id);

        Project project = projectRepository.findById(id)
                .orElseThrow(() -> new ProjectNotFoundException(
                        "Project not found with id: " + id));

        // OpenFeign call — looks like normal method call
        // but actually makes HTTP GET to task-service
        log.info("Calling task-service via OpenFeign for projectId: {}", id);

        List<TaskResponseDto> tasks = taskClient.getTasksByProjectId(id);   // taskClient is OpenFeign client.

        log.info("Tasks fetched: {}", tasks.size());

        return mapToDto(project, tasks);
    }


    // Fallback method for getProjectWithTasks Must have same parameters + Throwable at end
    // Called when circuit breaker is OPEN or all retries exhausted
    public ProjectResponseDto getProjectWithTasksFallback(Long id, Throwable throwable)
    {
        log.warn("CIRCUIT BREAKER fallback for projectId: {} | Reason: {}",
                id, throwable.getMessage());

        Project project = projectRepository.findById(id)
                .orElseThrow(() -> new ProjectNotFoundException(
                        "Project not found with id: " + id));

        // Return project without tasks + a message
        TaskResponseDto unavailableTask = TaskResponseDto.builder()
                .taskName("Task service unavailable")
                .description("Circuit breaker open — task-service is down. " +
                        "Reason: " + throwable.getMessage())
                .status("UNAVAILABLE")
                .projectId(id)
                .build();

        return mapToDto(project, List.of(unavailableTask));
    }

    // @Override means This method comes from interface.
    // Compiler verifies that this method actually exists inside
    // If method name is wrong,compiler throws an error.
    @Override
    // @Transactional(readOnly = true) — tells JPA this is read operation
    // JPA skips dirty checking (change detection) — better performance for reads
    @Transactional(readOnly = true)
    // another Resilience 4j feature. // If call fails, retry it according to configured retry policy given in application.yml file
    @CircuitBreaker(
            name = "taskResilienceBreaker",
            fallbackMethod = "getProjectWithTasksResilienceFallback"
    )
    @Retry(name = "taskResilienceRetry")
    // fallbackMethod - If protected operation fails according to circuit-breaker configuration, execute this fallback method.
    public ProjectResponseDto getProjectWithTasksResilience(Long id) {
        log.info("=== RESILIENCE ENDPOINT ===");
        log.info("Fetching project with tasks (resilience) for id: {}", id);

        Project project = projectRepository.findById(id)
                .orElseThrow(() -> new ProjectNotFoundException(
                        "Project not found with id: " + id));

        log.info("Calling task-service via TaskResilienceClient (NO fallback) for projectId: {}", id);

        // This will throw FeignException if task-service is down
        // No fallback class to catch it → Resilience 4j sees the exception
        List<TaskResponseDto> tasks = taskResilienceClient.getTasksByProjectId(id);

        log.info("Tasks fetched successfully: {}", tasks.size());
        return mapToDto(project, tasks);
    }

    // Fallback method for getProjectWithTasks Must have same parameters + Throwable at end
    // Called when circuit breaker is OPEN or all retries exhausted
    // Resilience 4j fallback method Called only after ALL retries are exhausted OR circuit breaker is already OPEN
    // In logs:
    // RETRY: attempt 1 failed → wait 3s
    // RETRY: attempt 2 failed → wait 3s
    // RETRY: attempt 3 failed → give up
    // FALLBACK: called now
    public ProjectResponseDto getProjectWithTasksResilienceFallback(
            Long id, Throwable throwable)
    {
        log.warn("=== RESILIENCE4J FALLBACK TRIGGERED ===");
        log.warn("projectId: {} | Reason: {}", id, throwable.getMessage());
        log.warn("Throwable type: {}", throwable.getClass().getSimpleName());

        Project project = projectRepository.findById(id)
                .orElseThrow(() -> new ProjectNotFoundException(
                        "Project not found with id: " + id));

        // Return project without tasks + a message
        TaskResponseDto unavailableTask = TaskResponseDto.builder()
                .taskName("Task service unavailable — Resilience4j fallback")
                .description("All retries exhausted OR circuit breaker OPEN. " +
                        "Reason: " + throwable.getMessage())
                .status("UNAVAILABLE")
                .projectId(id)
                .build();

        return mapToDto(project, List.of(unavailableTask));
    }


//    @Override
//    @Transactional(readOnly = true)
//    public List<ProjectResponseDto> getAllProjects() {
//        return projectRepository.findAll()
//                .stream()
//                .map(p -> mapToDto(p, List.of()))
//                .collect(Collectors.toList());
//    }


    // Basic Pagination + Sorting - No filtering — just page through all tasks
    // sortDir determines Sort.Direction
    // Pageable bundles page + size + sort together

    // @Override means This method comes from interface.
    @Override
    // @Transactional(readOnly = true) — tells JPA this is read operation
    @Transactional(readOnly = true)
    public PagedResponse<ProjectResponseDto> getAllProjects(int page, int size,
                                                            String sortBy, String sortDir)
    {       // Spring Data pagination is 0-based.page = 0 → first page

        log.info("Fetching projects - page:{} size:{} sortBy:{} sortDir:{}",
                page, size, sortBy, sortDir);

        // Build sort direction
        // Spring Data takes care of translating entity property into appropriate database column according to JPA mapping.
        Sort sort = sortDir.equalsIgnoreCase("asc")
                ? Sort.by(sortBy).ascending()
                : Sort.by(sortBy).descending();

        // Pageable bundles page + size + sort into one object    // Pageable is Spring Data JPA interface
        Pageable pageable = PageRequest.of(page, size, sort);

        // Spring Data JPA handles the SQL:
        // SELECT * FROM tasks ORDER BY sortBy LIMIT size OFFSET page*size
        Page<Project> projectPage = projectRepository.findAll(pageable);

        return buildPagedResponse(projectPage);
    }

    // Pagination + Sorting + Filtering combined
    // Uses Specification for dynamic WHERE clause
    // Client can mix any combination of filters

    // @Override means This method comes from interface.
    @Override
    // @Transactional(readOnly = true) — tells JPA this is read operation
    @Transactional(readOnly = true)
    public PagedResponse<ProjectResponseDto> getProjectsWithFilter(ProjectFilterDto filterDto)
    {
        log.info("Fetching projects with filter: status={}, name={}",
                filterDto.getStatus(), filterDto.getProjectName());

        // Build sort
        // Spring Data takes care of translating entity property into appropriate database column according to JPA mapping.
        Sort sort = filterDto.getSortDir().equalsIgnoreCase("asc")
                ? Sort.by(filterDto.getSortBy()).ascending()
                : Sort.by(filterDto.getSortBy()).descending();

        // Pageable bundles page + size + sort into one object    // Pageable is Spring Data JPA interface
        Pageable pageable = PageRequest.of(
                filterDto.getPage(),
                filterDto.getSize(),
                sort);

        // Build dynamic specification from filter criteria
        ProjectSpecification specification = new ProjectSpecification(
                filterDto.getProjectName(),
                filterDto.getStatus());

        Page<Project> projectPage = projectRepository.findAll(specification, pageable);

        return buildPagedResponse(projectPage);
    }



    @Override
    @Transactional
    public ProjectResponseDto updateProject(Long id, ProjectRequestDto requestDto) {
        Project project = projectRepository.findById(id)
                .orElseThrow(() -> new ProjectNotFoundException(
                        "Project not found with id: " + id));
        project.setProjectName(requestDto.getProjectName());
        project.setDescription(requestDto.getDescription());
        project.setStatus(requestDto.getStatus());
        return mapToDto(projectRepository.save(project), List.of());
    }

    @Override
    @Transactional
    public void deleteProject(Long id) {
        Project project = projectRepository.findById(id)
                .orElseThrow(() -> new ProjectNotFoundException(
                        "Project not found with id: " + id));
        projectRepository.delete(project);
    }


    private ProjectResponseDto mapToDto(Project project, List<TaskResponseDto> tasks) {
        return ProjectResponseDto.builder()
                .id(project.getId())
                .projectName(project.getProjectName())
                .description(project.getDescription())
                .status(project.getStatus())
                .tasks(tasks)
                .build();
    }

    // Build PagedResponse from Spring's Page object
    // Page<Project> → PagedResponse<ProjectResponseDto>

    private PagedResponse<ProjectResponseDto> buildPagedResponse(Page<Project> projectPage) {
        List<ProjectResponseDto> content = projectPage.getContent()
                .stream()
                .map(p -> mapToDto(p, List.of()))
                .collect(Collectors.toList());

        // Here specifying that content of PagedResponse is list of ProjectResponseDto objects
        // <ProjectResponseDto> part is specifying type parameter of PagedResponse class
        return PagedResponse.<ProjectResponseDto>builder()
                .content(content)
                .pageNumber(projectPage.getNumber())
                .pageSize(projectPage.getSize())
                .totalElements(projectPage.getTotalElements())
                .totalPages(projectPage.getTotalPages())
                .lastPage(projectPage.isLast())
                .firstPage(projectPage.isFirst())
                .build();
    }

}


// complete Flow for GET /projects/projectId/tasks

//                    Client
//                      |
//                      | GET /projects/101/tasks
//                      v
//              ┌─────────────────┐
//              │ project-service │
//              └────────┬────────┘
//                       |
//                       v
//              getProjectWithTasks(101)
//                       |
//            ┌──────────┴──────────┐
//            |                     |
//            v                     v
//      Project DB             Resilience4j
//            |                     |
//            v                     v
//      Project entity       OpenFeign call
//                                  |
//                                  v
//                           ┌──────────────┐
//                           │ task-service │
//                           └──────┬───────┘
//                                  |
//                                  v
//                              Task DB
//                                  |
//                                  v
//                          TaskResponseDto[]
//                                  |
//                                  v
//                          project-service receives
//                                  |
//                                  v
//                      mapToDto(project,tasks)
//                                  |
//                                  v
//                          ProjectResponseDto
//                                  |
//                                  v
//                               Client



// Why Retry is Not Working in GET /projects/projectId/tasks

//project-service calls task-service via OpenFeign
//        ↓
//task-service is DOWN
//        ↓
//OpenFeign sees failure
//        ↓
//OpenFeign checks → "do I have a fallback class?"
//        ↓
//YES → TaskClientFallback.getTasksByProjectId() runs
//        ↓
//Returns "Task service unavailable" response IMMEDIATELY
//        ↓
//Resilience 4j never sees an exception Because OpenFeign already swallowed the failure and returned normal response

//FROM RESILIENCE4J PERSPECTIVE:
// "Everything is fine, I got a response"
// No failure recorded → No retry → No circuit breaker trip