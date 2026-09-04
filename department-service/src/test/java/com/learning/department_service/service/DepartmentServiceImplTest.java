// Unit Test (Service Layer)
// All dependencies (DepartmentRepository) are mocked.

package com.learning.department_service.service;

import com.learning.department_service.Dto.DepartmentRequestDto;
import com.learning.department_service.Dto.DepartmentResponseDto;
import com.learning.department_service.Entity.Department;
import com.learning.department_service.Exception.DepartmentNotFoundException;
import com.learning.department_service.Repository.DepartmentRepository;
import com.learning.department_service.Service.DepartmentServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Optional;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;


// Activates Mockito for this test class
// No Spring context loaded — pure Java test and Very fast execution
@ExtendWith(MockitoExtension.class)
public class DepartmentServiceImplTest
{
    // @Mock — creates fake DepartmentRepository
    // Does NOT hit real database and control what it returns
    @Mock
    private DepartmentRepository departmentRepository;

    // @InjectMocks — creates real DepartmentServiceImpl
    // and injects @Mock above into it
    @InjectMocks
    private DepartmentServiceImpl departmentService;

    // Test data — reused across tests
    private Department department;
    private DepartmentRequestDto departmentRequestDto;
    private DepartmentResponseDto departmentResponseDto;

    // @BeforeEach — runs before every @Test method
    // Sets up fresh test data for each test
    @BeforeEach
    void setUp() {
        department = Department.builder()
                .id(1L)
                .departmentCode("IT001")
                .departmentName("Information Technology")
                .location("Chennai")
                .build();

        departmentRequestDto = DepartmentRequestDto.builder()
                .departmentCode("IT001")
                .departmentName("Information Technology")
                .location("Chennai")
                .build();

        departmentResponseDto = DepartmentResponseDto.builder()
                .id(1L)
                .departmentCode("IT001")
                .departmentName("Information Technology")
                .location("Chennai")
                .build();
    }


    // TEST 1 — createDepartment success
    // Scenario: valid input → saved → response returned
    @Test
    @DisplayName("Should create department successfully")
    void createDepartment_ValidInput_ReturnsDepartmentResponse() {

        // GIVEN — set up what mock should return
        // when repository.save() is called with any Department object
        // return our test department
        when(departmentRepository.save(any(Department.class)))
                .thenReturn(department);

        // WHEN — call the actual service method
        DepartmentResponseDto result = departmentService.createDepartment(departmentRequestDto);

        // THEN — verify the result is correct
        assertThat(result).isNotNull();
        assertThat(result.getDepartmentCode()).isEqualTo("IT001");
        assertThat(result.getDepartmentName()).isEqualTo("Information Technology");
        assertThat(result.getLocation()).isEqualTo("Chennai");
        assertThat(result.getId()).isEqualTo(1L);

        // Verify repository.save() was actually called once
        verify(departmentRepository, times(1)).save(any(Department.class));
    }


    // TEST 8 — deleteDepartment success
    @Test
    @DisplayName("Should delete department successfully")
    void deleteDepartment_ValidId_DeletesSuccessfully() {

        when(departmentRepository.findById(1L))
                .thenReturn(Optional.of(department));

        // doNothing() — mock void method (delete returns nothing)
        doNothing().when(departmentRepository).delete(department);

        // WHEN — should not throw
        assertThatCode(() -> departmentService.deleteDepartment(1L))
                .doesNotThrowAnyException();

        // Verify delete was actually called
        verify(departmentRepository, times(1)).delete(department);
    }

    // TEST 9 — deleteDepartment NOT FOUND
    @Test
    @DisplayName("Should throw exception when deleting non-existent department")
    void deleteDepartment_InvalidId_ThrowsException() {

        when(departmentRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> departmentService.deleteDepartment(99L))
                .isInstanceOf(DepartmentNotFoundException.class)
                .hasMessageContaining("99");

        // delete never called because exception thrown first
        verify(departmentRepository, never()).delete(any(Department.class));
    }

}
