// Dispatcher Servlet - Every single HTTP request that hits application passes
// through DispatcherServlet first — before reaching @RestController.

package com.learning.department_service.Controller;

import com.learning.department_service.Dto.DepartmentRequestDto;
import com.learning.department_service.Dto.DepartmentResponseDto;
import com.learning.department_service.Service.DepartmentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/departments")
@RequiredArgsConstructor
@Tag(name = "Department API", description = "Endpoints for managing departments")

public class DepartmentController
{
    private final DepartmentService departmentService;

    @PostMapping
    @Operation(summary = "Create a new department")     // Adds API description in Swagger.
    public ResponseEntity<DepartmentResponseDto> createDepartment(
            @Valid @RequestBody DepartmentRequestDto departmentRequestDto)
    {    // ResponseEntity - returns HTTP status and body    // @RequestBody - Converts JSON into Java object.
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(departmentService.createDepartment(departmentRequestDto));

    }

    @GetMapping("/{id}")
    @Operation(summary = "Get department by ID")
    public ResponseEntity<DepartmentResponseDto> getDepartmentById(@PathVariable Long id)
    {    // ResponseEntity - returns HTTP status and body  // @PathVariable - Extracts value from URL path.
        return ResponseEntity.ok(departmentService.getDepartmentById(id));  // Response 200 OK
    }

    @GetMapping("/code/{code}")
    @Operation(summary = "Get department by code")
    public ResponseEntity<DepartmentResponseDto> getDepartmentByCode(@PathVariable String code)
    {   // ResponseEntity - returns HTTP status and body  // @PathVariable - Extracts value from URL path.
        return ResponseEntity.ok(departmentService.getDepartmentByCode(code));  // Response 200 OK
    }

    @GetMapping
    @Operation(summary = "Get all departments")
    public ResponseEntity<List<DepartmentResponseDto>> getAllDepartments()
    {   // ResponseEntity - returns HTTP status and body
        return ResponseEntity.ok(departmentService.getAllDepartments());    // Response 200 OK and return all department data
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update department")
    public ResponseEntity<DepartmentResponseDto> updateDepartment(
            @PathVariable Long id,
            @Valid @RequestBody DepartmentRequestDto requestDto) {
        return ResponseEntity.ok(departmentService.updateDepartment(id, requestDto));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete department")
    public ResponseEntity<Void> deleteDepartment(@PathVariable Long id) {
        departmentService.deleteDepartment(id);
        return ResponseEntity.noContent().build();
    }
}


//POST /api/departments
//        ↓
//DispatcherServlet receives request
//        ↓
//HandlerMapping scans all @RestController classes
//→ finds @PostMapping in DepartmentController
//→ maps this URL to createDepartment() method
//        ↓
//HandlerAdapter calls createDepartment()
//→ @RequestBody triggers HttpMessageConverter
//→ converts incoming JSON → DepartmentRequestDto Java object
//→ @Valid triggers validation on the DTO
//        ↓
//createDepartment() executes
//→ calls DepartmentService
//→ saves to DB
//→ returns DepartmentResponseDto
//        ↓
//HttpMessageConverter converts
//DepartmentResponseDto Java object → JSON
//        ↓
//DispatcherServlet sends 201 response back to client
