package com.learning.employee_service.Service;


import com.learning.employee_service.Dto.DepartmentResponseDto;
import com.learning.employee_service.Dto.EmployeeRequestDto;
import com.learning.employee_service.Dto.EmployeeResponseDto;
import com.learning.employee_service.Entity.Employee;
import com.learning.employee_service.Event.EmployeeCreatedEvent;
import com.learning.employee_service.Event.EmployeeDeletedEvent;
import com.learning.employee_service.Exception.EmployeeNotFoundException;
import com.learning.employee_service.Repository.EmployeeRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.reactive.function.client.WebClient;
import java.util.List;
import java.util.stream.Collectors;

@Service    // spring automatically creates object for this class
@RequiredArgsConstructor    // Automatically generates constructor for all final fields.
@Slf4j      // Provides logging functionality
public class EmployeeServiceImpl implements  EmployeeService
{

    private final EmployeeRepository employeeRepository;
    private final WebClient webClient;

    // KafkaTemplate sends messages to Kafka topics
    private final KafkaTemplate<String, Object> kafkaTemplate;

    // @Override means This method comes from the interface.
    // Compiler verifies that this method actually exists inside
    // If method name is wrong,compiler throws an error.
    @Override
    // if anything fails inside this method,entire DB operation is rolled back automatically
    @Transactional
    public EmployeeResponseDto createEmployee(EmployeeRequestDto requestDto) {
        log.info("Creating employee with email: {}", requestDto.getEmail());

        DepartmentResponseDto department = webClient.get()
                .uri("/api/departments/code/" + requestDto.getDepartmentCode())
                .retrieve()     // Executes the request.
                .bodyToMono(DepartmentResponseDto.class)    // Convert response body into Java object (Mono = Reactive object containing one value)
                .block();   // synchronous call    // Wait for response.

        if (department == null) {
            throw new RuntimeException("Department not found: " + requestDto.getDepartmentCode());
        }

        Employee employee = Employee.builder()
                .firstName(requestDto.getFirstName())
                .lastName(requestDto.getLastName())
                .email(requestDto.getEmail())
                .jobTitle(requestDto.getJobTitle())
                .departmentCode(requestDto.getDepartmentCode())
                .build();

        Employee saved = employeeRepository.save(employee);
        log.info("Employee created with id: {}", saved.getId());

        // PUBLISH EVENT TO KAFKA after successful save
        // notification-service will consume this event
        // employee-service does NOT wait for notification to complete — fire and forget
        EmployeeCreatedEvent event = EmployeeCreatedEvent.builder()
                .employeeId(saved.getId())
                .firstName(saved.getFirstName())
                .lastName(saved.getLastName())
                .email(saved.getEmail())
                .departmentCode(saved.getDepartmentCode())
                .eventType("EMPLOYEE_CREATED")
                .build();

        kafkaTemplate.send("employee-created", event);
        log.info("EmployeeCreatedEvent published to Kafka for id: {}", saved.getId());

        return mapToResponseDto(saved, department);
    }


    // @Override means This method comes from interface.
    // Compiler verifies that this method actually exists inside If method name is wrong,compiler throws an error.
    @Override

    // @Cacheable — first call hits DB and stores result in "employees" cache with key = employee id.
    // Subsequent calls with same id return from cache without hitting DB at all.
    @Cacheable(value = "employees", key = "#id")

    // @Transactional(readOnly = true) — tells JPA this is read operation
    // JPA skips dirty checking (change detection) — better performance for reads
    @Transactional(readOnly = true)
    public EmployeeResponseDto getEmployeeById(Long id) {
        log.info("Fetching employee from DB with id: {}", id);

        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> new EmployeeNotFoundException(
                        "Employee not found with id: " + id));

        // Fetch department details from department-service
        DepartmentResponseDto department = webClient.get()  // Creates HTTP GET request.
                .uri("/api/departments/code/" + employee.getDepartmentCode())
                .retrieve() // Executes the request.
                .bodyToMono(DepartmentResponseDto.class)    // Convert response body into Java object (Mono = Reactive object containing one value)
                .block();   // synchronous call    // Wait for response.

        return mapToResponseDto(employee, department);
    }

    // @Override means This method comes from interface.
    // Compiler verifies that this method actually exists inside If method name is wrong,compiler throws an error.
    @Override

    // @Transactional(readOnly = true) — tells JPA this is read operation
    // JPA skips dirty checking (change detection) — better performance for reads
    @Transactional(readOnly = true)
    public List<EmployeeResponseDto> getAllEmployees() {

        return employeeRepository.findAll()

                // uses Java Stream API to convert each Employee entity into EmployeeResponse DTO through map() operation
                // and finally collects results into a list using Collectors.toList().
                .stream()   // Convert List into Stream for processing
                .map(employee -> {
                    DepartmentResponseDto department = webClient.get()  // Creates HTTP GET request.
                            .uri("/api/departments/code/" + employee.getDepartmentCode())
                            .retrieve() // Executes the request.
                            .bodyToMono(DepartmentResponseDto.class)    // Convert response body into Java object (Mono = Reactive object containing one value)
                            .block();   // synchronous call    // Wait for response.
                    return mapToResponseDto(employee, department);
                })
                .collect(Collectors.toList());   // Convert Stream Back to List
    }

    // @Override means This method comes from interface.
    // Compiler verifies that this method actually exists inside If method name is wrong,compiler throws an error.
    @Override

    // @Transactional(readOnly = true) — tells JPA this is read operation
    // JPA skips dirty checking (change detection) — better performance for reads
    @Transactional(readOnly = true)
    public List<EmployeeResponseDto> getEmployeesByDepartment(String departmentCode) {
        return employeeRepository.findByDepartmentCode(departmentCode)

                // uses Java Stream API to convert each Employee entity into EmployeeResponse DTO through map() operation
                // and finally collects results into a list using Collectors.toList().
                .stream()   // Convert List into Stream for processing
                .map(employee -> {
                    DepartmentResponseDto department = webClient.get()  // Creates HTTP GET request.
                            .uri("/api/departments/code/" + employee.getDepartmentCode())
                            .retrieve() // Executes the request.
                            .bodyToMono(DepartmentResponseDto.class)    // Convert response body into Java object (Mono = Reactive object containing one value)
                            .block();   // synchronous call    // Wait for response.
                    return mapToResponseDto(employee, department);
                })
                .collect(Collectors.toList());   // Convert Stream Back to List
    }


    // @Override means This method comes from interface.
    // Compiler verifies that this method actually exists inside If method name is wrong,compiler throws error.
    @Override

    // if anything fails inside this method,entire DB operation is rolled back automatically
    @Transactional

    // @CacheEvict — when employee is updated,remove old cached data for that id
    // so next call fetches fresh data from DB
    @CacheEvict(value = "employees", key = "#id")
    public EmployeeResponseDto updateEmployee(Long id, EmployeeRequestDto requestDto) {
        log.info("Updating employee with id: {}", id);

        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> new EmployeeNotFoundException(
                        "Employee not found with id: " + id));

        employee.setFirstName(requestDto.getFirstName());
        employee.setLastName(requestDto.getLastName());
        employee.setEmail(requestDto.getEmail());
        employee.setJobTitle(requestDto.getJobTitle());
        employee.setDepartmentCode(requestDto.getDepartmentCode());

        Employee updated = employeeRepository.save(employee);

        DepartmentResponseDto department = webClient.get()  // Creates HTTP GET request.
                .uri("/api/departments/code/" + updated.getDepartmentCode())
                .retrieve() // Executes the request.
                .bodyToMono(DepartmentResponseDto.class)    // Convert response body into Java object (Mono = Reactive object containing one value)
                .block();   // synchronous call    // Wait for response.

        return mapToResponseDto(updated, department);
    }

    // @Override means This method comes from interface.
    // Compiler verifies that this method actually exists inside If method name is wrong,compiler throws error.
    @Override

    // if anything fails inside this method,entire DB operation is rolled back automatically
    @Transactional

    // @CacheEvict — remove from cache on delete too
    @CacheEvict(value = "employees", key = "#id")
    public void deleteEmployee(Long id)
    {
        log.info("Deleting employee with id: {}", id);
        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> new EmployeeNotFoundException(
                        "Employee not found with id: " + id));
        employeeRepository.delete(employee);

        // Publish delete event to Kafka
        EmployeeDeletedEvent event = EmployeeDeletedEvent.builder()
                .employeeId(id)
                .email(employee.getEmail())
                .eventType("EMPLOYEE_DELETED")
                .build();

        kafkaTemplate.send("employee-deleted", event);
        log.info("EmployeeDeletedEvent published to Kafka for id: {}", id);

    }


    // Private mapper — Entity → Response DTO
    private EmployeeResponseDto mapToResponseDto(Employee employee, DepartmentResponseDto department)
    {
        return EmployeeResponseDto.builder()
                .id(employee.getId())
                .firstName(employee.getFirstName())
                .lastName(employee.getLastName())
                .email(employee.getEmail())
                .jobTitle(employee.getJobTitle())
                .departmentCode(employee.getDepartmentCode())
                .department(department)
                .build();
    }

}