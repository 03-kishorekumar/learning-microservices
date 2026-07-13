package com.learning.department_service.Service;


import com.learning.department_service.Dto.DepartmentRequestDto;
import com.learning.department_service.Dto.DepartmentResponseDto;
import java.util.List;

public interface DepartmentService
{   // Its interface and specifies what methods must exist, but not how they are implemented.
    // There are no braces {}.Because interfaces only declare methods.
    DepartmentResponseDto createDepartment(DepartmentRequestDto requestDto);

    DepartmentResponseDto getDepartmentById(Long id);

    DepartmentResponseDto getDepartmentByCode(String code);

    List<DepartmentResponseDto> getAllDepartments();

    DepartmentResponseDto updateDepartment(Long id, DepartmentRequestDto requestDto);

    void deleteDepartment(Long id);
}

                //Client
//                   │
//                   ▼
            //DepartmentController
//                   │
    //calls interface methods
//                   ▼
            //DepartmentService
//                   │
    //implemented by
//                   ▼
            //DepartmentServiceImpl
//                   │
//                   ▼
            //DepartmentRepository
//                   │
//                   ▼
            //MySQL Database