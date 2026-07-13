package com.learning.employee_service.Service;

import com.learning.employee_service.Dto.EmployeeRequestDto;
import com.learning.employee_service.Dto.EmployeeResponseDto;

import java.util.List;

public interface EmployeeService
{
    EmployeeResponseDto createEmployee(EmployeeRequestDto requestDto);

    EmployeeResponseDto getEmployeeById(Long id);

    List<EmployeeResponseDto> getAllEmployees();

    List<EmployeeResponseDto> getEmployeesByDepartment(String departmentCode);

    EmployeeResponseDto updateEmployee(Long id, EmployeeRequestDto requestDto);

    void deleteEmployee(Long id);
}
