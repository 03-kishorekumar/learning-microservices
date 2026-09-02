// ByDefault @Transactional ONLY rolls back on: RuntimeException and Error
// It does NOT roll back on checked exceptions (Exception, IOException etc.) unless tell it to

//  Client calls → DepartmentServiceImpl PROXY (Spring created)
//                      ↓
//        BEGIN TRANSACTION (Spring opens DB connection)
//                      ↓
//        YOUR actual method runs
//                      ↓
//        Success? → COMMIT   |   Exception? → ROLLBACK


package com.learning.task_service.Service;


import com.learning.task_service.Dto.PagedResponse;
import com.learning.task_service.Dto.TaskFilterDto;
import com.learning.task_service.Dto.TaskRequestDto;
import com.learning.task_service.Dto.TaskResponseDto;
import com.learning.task_service.Entity.Task;
import com.learning.task_service.Exception.TaskNotFoundException;
import com.learning.task_service.Repository.TaskRepository;
import com.learning.task_service.Specification.TaskSpecification;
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

public class TaskServiceImpl implements TaskService
{
    private final TaskRepository taskRepository;

    // @Override means This method comes from the interface.
    // Compiler verifies that this method actually exists inside
    // If method name is wrong,compiler throws an error.
    @Override

    // if anything fails inside this method,entire DB operation is rolled back automatically
    // RuntimeException triggers automatic rollback
    @Transactional
    public TaskResponseDto createTask(TaskRequestDto requestDto)
    {
        // STEP 1 — Spring opens a DB transaction HERE (before this line runs)

        log.info("Creating task: {}", requestDto.getTaskName());        // Logs for creation process

        Task task = Task.builder()
                .taskName(requestDto.getTaskName())
                .description(requestDto.getDescription())
                .status(requestDto.getStatus())
                .projectId(requestDto.getProjectId())
                .build();

        // STEP 2 — save() is called BUT data is NOT committed to DB yet
        // It is held in pending transaction (in memory / DB buffer)
        // STEP 3 — If any exception occurs here, Spring will roll back transaction
        // and the save() will be undone
        return mapToDto(taskRepository.save(task));
    }


    // @Override means This method comes from the interface.
    // Compiler verifies that this method actually exists inside
    // If method name is wrong,compiler throws an error.
    @Override

    // @Transactional(readOnly = true) — tells JPA this is read operation
    // JPA skips dirty checking (change detection) — better performance for reads
    @Transactional(readOnly = true)
    public TaskResponseDto getTaskById(Long id)
    {
        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new TaskNotFoundException(
                        "Task not found with id: " + id));

        return mapToDto(task);

        // Transaction ends — nothing to commit (read only)
    }


//    // @Override means This method comes from the interface.
//    @Override
//    // @Transactional(readOnly = true) — tells JPA this is read operation
//    @Transactional(readOnly = true)
//    public List<TaskResponseDto> getAllTasks()
//    {
//        // uses Java Stream API to convert each entity into Response DTO through map() operation
//        // and finally collects results into a list using Collectors.toList().
//        return taskRepository.findAll()
//                .stream()   // Convert List into Stream for processing
//                .map(this::mapToDto)    // Java 8 Method Reference (For every item in stream, call current class's mapToResponse() method.)   // Convert Each Entity to DTO.
//                .collect(Collectors.toList());  // Convert Stream Back to List
//    }


    // Basic Pagination + Sorting - No filtering — just page through all tasks
    // sortDir determines Sort.Direction
    // Pageable bundles page + size + sort together

    // @Override means This method comes from interface.
    @Override
    // @Transactional(readOnly = true) — tells JPA this is read operation
    @Transactional(readOnly = true)
    public PagedResponse<TaskResponseDto> getAllTasks(int page, int size,
                                                      String sortBy, String sortDir)
    {       // Spring Data pagination is 0-based.page = 0 → first page

        log.info("Fetching tasks - page:{} size:{} sortBy:{} sortDir:{}",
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
        Page<Task> taskPage = taskRepository.findAll(pageable);

        return buildPagedResponse(taskPage);
    }

    // Pagination + Sorting + Filtering combined
    // Uses Specification for dynamic WHERE clause
    // Client can mix any combination of filters

    // @Override means This method comes from interface.
    @Override
    // @Transactional(readOnly = true) — tells JPA this is read operation
    @Transactional(readOnly = true)
    public PagedResponse<TaskResponseDto> getTasksWithFilter(TaskFilterDto filterDto)

    {
        log.info("Fetching tasks with filters: status={}, projectId={}, taskName={}",
                filterDto.getStatus(), filterDto.getProjectId(), filterDto.getTaskName());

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
        TaskSpecification specification = new TaskSpecification(
                filterDto.getTaskName(),
                filterDto.getStatus(),
                filterDto.getProjectId());

        // findAll(spec, pageable) — Spring generates SQL dynamically
        // Example: SELECT * FROM tasks
        //          WHERE status = 'TODO'
        //          AND project_id = 1
        //          ORDER BY task_name ASC
        //          LIMIT 10 OFFSET 0
        Page<Task> taskPage = taskRepository.findAll(specification, pageable);

        return buildPagedResponse(taskPage);
    }

    // @Override means This method comes from the interface.
    // Compiler verifies that this method actually exists inside
    // If method name is wrong,compiler throws an error.
    @Override
    // @Transactional(readOnly = true) — tells JPA this is read operation
    @Transactional(readOnly = true)
    public List<TaskResponseDto> getTasksByProjectId(Long projectId)
    {
        log.info("Fetching tasks for project: {}", projectId);

        return taskRepository.findByProjectId(projectId)
                .stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    // @Override means This method comes from interface.
    // Compiler verifies that this method actually exists inside
    // If method name is wrong,compiler throws an error.
    @Override
    // @Transactional(readOnly = true) — tells JPA this is read operation
    @Transactional
    public TaskResponseDto updateTask(Long id, TaskRequestDto requestDto) {
        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new TaskNotFoundException(
                        "Task not found with id: " + id));
        task.setTaskName(requestDto.getTaskName());
        task.setDescription(requestDto.getDescription());
        task.setStatus(requestDto.getStatus());
        task.setProjectId(requestDto.getProjectId());
        return mapToDto(taskRepository.save(task));
    }

    // @Override means This method comes from interface.
    // Compiler verifies that this method actually exists inside
    // If method name is wrong,compiler throws an error.
    @Override

    // if anything fails inside this method,entire DB operation is rolled back automatically
    @Transactional
    public void deleteTask(Long id)
    {
        // Transaction begins
        log.info("Deleting department with id: {}", id);

        // First checks if task exists
        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new TaskNotFoundException(
                        "Task not found with id: " + id));

        // If id doesn't exist → TaskNotFoundException thrown
        // → RuntimeException → Spring ROLLS BACK
        // → delete below never even runs

        // Only reaches here if department was found
        taskRepository.delete(task);

        // Method completes → COMMIT → deleted from DB
    }

    // private mapper — entity to response DTO conversion
    private TaskResponseDto mapToDto(Task task)
    {
        return TaskResponseDto.builder()
                .id(task.getId())
                .taskName(task.getTaskName())
                .description(task.getDescription())
                .status(task.getStatus())
                .projectId(task.getProjectId())
                .build();
    }


    // Build PagedResponse from Spring's Page object
    // Page<Task> → PagedResponse<TaskResponseDto>

    private PagedResponse<TaskResponseDto> buildPagedResponse(Page<Task> taskPage)
    {
        List<TaskResponseDto> content = taskPage.getContent()
                .stream()
                // :: operator is used to refer to instance methods without creating instance of class
                // method reference is equivalent to task -> mapToDto(task)
                .map(this::mapToDto)
                .collect(Collectors.toList());


        // Here specifying that content of PagedResponse is list of TaskResponseDto objects
        // <TaskResponseDto> part is specifying type parameter of PagedResponse class
        return PagedResponse.<TaskResponseDto>builder()
                .content(content)
                .pageNumber(taskPage.getNumber())
                .pageSize(taskPage.getSize())
                .totalElements(taskPage.getTotalElements())
                .totalPages(taskPage.getTotalPages())
                .lastPage(taskPage.isLast())
                .firstPage(taskPage.isFirst())
                .build();
    }
}
