package com.learning.employee_service.Controller;


import com.learning.employee_service.Dto.EmployeeRequestDto;
import com.learning.employee_service.Dto.EmployeeResponseDto;
import com.learning.employee_service.Service.EmployeeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/employees")
@RequiredArgsConstructor
@Tag(name = "Employee API", description = "Endpoints for managing employees")
public class EmployeeController
{

    private final EmployeeService employeeService;

    @PostMapping
    @Operation(summary = "Create new employee")      // Adds API description in Swagger.
    public ResponseEntity<EmployeeResponseDto> createEmployee(
            @Valid @RequestBody EmployeeRequestDto requestDto)
    {   // ResponseEntity - returns HTTP status and body    // @RequestBody - Converts JSON into Java object.
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(employeeService.createEmployee(requestDto));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get employee by ID")
    public ResponseEntity<EmployeeResponseDto> getEmployeeById(@PathVariable Long id)
    {   // ResponseEntity - returns HTTP status and body  // @PathVariable - Extracts value from URL path.
        return ResponseEntity.ok(employeeService.getEmployeeById(id));
    }

    @GetMapping
    @Operation(summary = "Get all employees")
    public ResponseEntity<List<EmployeeResponseDto>> getAllEmployees()
    {   // ResponseEntity - returns HTTP status and body
        return ResponseEntity.ok(employeeService.getAllEmployees());    // Response 200 OK and return all department data
    }

    @GetMapping("/department/{code}")
    @Operation(summary = "Get employees by department code")
    public ResponseEntity<List<EmployeeResponseDto>> getByDepartment(
            @PathVariable String code)
    {    // ResponseEntity - returns HTTP status and body  // @PathVariable - Extracts value from URL path.
        return ResponseEntity.ok(employeeService.getEmployeesByDepartment(code));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update employee")
    public ResponseEntity<EmployeeResponseDto> updateEmployee(
            @PathVariable Long id,
            @Valid @RequestBody EmployeeRequestDto requestDto) {
        return ResponseEntity.ok(employeeService.updateEmployee(id, requestDto));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete employee")
    public ResponseEntity<Void> deleteEmployee(@PathVariable Long id) {
        employeeService.deleteEmployee(id);
        return ResponseEntity.noContent().build();
    }

}

//Application Started
//        │
//Kafka Producer Initialized
//        │
//Connected to Kafka Cluster(Cluster ID)
//        │
//POST /employees
//        │
//Employee Saved
//        │
//Hibernate INSERT
//        │
//EmployeeCreatedEvent Created
//        │
//Kafka Topic
//        │
//Notification Service receives event
//        │
//Scheduler starts every 1 minute
//        │
//employeeRepository.count()
//        │
//Hibernate SELECT COUNT(*)
//        │
//Logs total employees
//        │
//Every 2 minutes
//        │
//Cleanup Scheduler executes
//        │
//Every few minutes
//        │
//Eureka Heartbeat
