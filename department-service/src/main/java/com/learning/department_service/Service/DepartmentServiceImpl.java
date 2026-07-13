// ByDefault @Transactional ONLY rolls back on: RuntimeException and Error
// It does NOT roll back on checked exceptions (Exception, IOException etc.) unless tell it to

//  Client calls → DepartmentServiceImpl PROXY (Spring created)
//                      ↓
//        BEGIN TRANSACTION (Spring opens DB connection)
//                      ↓
//        YOUR actual method runs
//                      ↓
//        Success? → COMMIT   |   Exception? → ROLLBACK


package com.learning.department_service.Service;

import com.learning.department_service.Dto.DepartmentRequestDto;
import com.learning.department_service.Dto.DepartmentResponseDto;
import com.learning.department_service.Entity.Department;
import com.learning.department_service.Exception.DepartmentNotFoundException;
import com.learning.department_service.Repository.DepartmentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.stream.Collectors;

@Service    // spring automatically creates object for this class
@RequiredArgsConstructor    // Automatically generates a constructor for all final fields.
@Slf4j      // Provides logging functionality

public class DepartmentServiceImpl implements DepartmentService
{
    private final DepartmentRepository departmentRepository;

    // @Override means This method comes from the interface.
    // Compiler verifies that this method actually exists inside
    // If method name is wrong,compiler throws an error.
    @Override
    // if anything fails inside this method,entire DB operation is rolled back automatically
    // // RuntimeException triggers automatic rollback
    @Transactional
    public DepartmentResponseDto createDepartment(DepartmentRequestDto requestDto)
    {
        // STEP 1 — Spring opens a DB transaction HERE (before this line runs)

        log.info("Creating department with code: {}", requestDto.getDepartmentCode());  // Logs for creation process

        Department department = Department.builder()
                .departmentCode(requestDto.getDepartmentCode())
                .departmentName(requestDto.getDepartmentName())
                .location(requestDto.getLocation())
                .build();

        // STEP 2 — save() is called BUT data is NOT committed to DB yet
        // It is held in pending transaction (in memory / DB buffer)
        Department saved = departmentRepository.save(department);
        log.info("Department created successfully with id: {}", saved.getId());

        // STEP 3 — If any exception occurs here, Spring will roll back transaction
        // and the save() will be undone
        return mapToResponseDto(saved);
    }


    // @Override means This method comes from the interface.
    // Compiler verifies that this method actually exists inside
    // If method name is wrong,compiler throws an error.
    @Override

    // @Transactional(readOnly = true) — tells JPA this is read operation
    // JPA skips dirty checking (change detection) — better performance for reads
    @Transactional(readOnly = true)
    public DepartmentResponseDto getDepartmentById(Long id)
    {
        log.info("Fetching department with id: {}", id);

        Department department = departmentRepository.findById(id)
                .orElseThrow(() -> new DepartmentNotFoundException(
                        "Department not found with id: " + id));

        return mapToResponseDto(department);

        // Transaction ends — nothing to commit (read only)
    }

    // @Override means This method comes from the interface.
    @Override
    // @Transactional(readOnly = true) — tells JPA this is read operation
    @Transactional(readOnly = true)
    public DepartmentResponseDto getDepartmentByCode(String code) {
        Department department = departmentRepository.findByDepartmentCode(code)
                .orElseThrow(() -> new DepartmentNotFoundException(
                        "Department not found with code: " + code));
        return mapToResponseDto(department);
    }

    // @Override means This method comes from the interface.
    @Override
    // @Transactional(readOnly = true) — tells JPA this is read operation
    @Transactional(readOnly = true)
    public List<DepartmentResponseDto> getAllDepartments()
    {
        // uses Java Stream API to convert each entity into Response DTO through map() operation
        // and finally collects results into a list using Collectors.toList().
        return departmentRepository.findAll()
                .stream()   // Convert List into Stream for processing
                .map(this::mapToResponseDto)    // Java 8 Method Reference (For every item in stream, call current class's mapToResponse() method.)   // Convert Each Entity to DTO.
                .collect(Collectors.toList());  // Convert Stream Back to List
    }

    // @Override means This method comes from interface.
    // Compiler verifies that this method actually exists inside
    // If method name is wrong,compiler throws an error.
    @Override
    // if anything fails inside this method,entire DB operation is rolled back automatically
    @Transactional
    public DepartmentResponseDto updateDepartment(Long id, DepartmentRequestDto requestDto)
    {
        // STEP 1 — Transaction begins
        log.info("Updating department with id: {}", id);

        // STEP 2 — First DB call (SELECT query)
        Department department = departmentRepository.findById(id)
                .orElseThrow(() -> new DepartmentNotFoundException(
                        "Department not found with id: " + id));

        // If DepartmentNotFoundException thrown here:
        // → This is a RuntimeException (extends RuntimeException)
        // → Spring ROLLS BACK — nothing committed


        // STEP 3 — Modifying the entity in memory
        department.setDepartmentName(requestDto.getDepartmentName());
        department.setDepartmentCode(requestDto.getDepartmentCode());
        department.setLocation(requestDto.getLocation());

        // STEP 4 — Second DB call (UPDATE query)
        // Still not committed — held in same transaction
        Department updated = departmentRepository.save(department);

        // STEP 5 — Method completes → Spring COMMITS
        // Both SELECT and UPDATE are part of same transaction
        return mapToResponseDto(updated);
    }

    // @Override means This method comes from interface.
    // Compiler verifies that this method actually exists inside
    // If method name is wrong,compiler throws an error.
    @Override
    // if anything fails inside this method,entire DB operation is rolled back automatically
    @Transactional
    public void deleteDepartment(Long id)
    {
        // Transaction begins
        log.info("Deleting department with id: {}", id);

        // First checks if department exists
        Department department = departmentRepository.findById(id)
                .orElseThrow(() -> new DepartmentNotFoundException(
                        "Department not found with id: " + id));

        // If id doesn't exist → DepartmentNotFoundException thrown
        // → RuntimeException → Spring ROLLS BACK
        // → delete below never even runs

        // Only reaches here if department was found
        departmentRepository.delete(department);

        // Method completes → COMMIT → deleted from DB
    }

    // private mapper — entity to response DTO conversion
    private DepartmentResponseDto mapToResponseDto(Department department) {
        return DepartmentResponseDto.builder()
                .id(department.getId())
                .departmentCode(department.getDepartmentCode())
                .departmentName(department.getDepartmentName())
                .location(department.getLocation())
                .build();
    }

}
