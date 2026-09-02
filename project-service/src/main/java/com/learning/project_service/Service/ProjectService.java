package com.learning.project_service.Service;

import com.learning.project_service.Dto.PagedResponse;
import com.learning.project_service.Dto.ProjectFilterDto;
import com.learning.project_service.Dto.ProjectRequestDto;
import com.learning.project_service.Dto.ProjectResponseDto;
import java.util.List;

public interface ProjectService
{
    ProjectResponseDto createProject(ProjectRequestDto requestDto);

    ProjectResponseDto getProjectById(Long id);

    // OpenFeign fallback handles failure
    ProjectResponseDto getProjectWithTasks(Long id);

    // Resilience 4j handles failure (retry + circuit breaker)
    ProjectResponseDto getProjectWithTasksResilience(Long id);

//    List<ProjectResponseDto> getAllProjects();

    // Pagination + Sorting
    PagedResponse<ProjectResponseDto> getAllProjects(int page, int size,
                                                     String sortBy, String sortDir);

    // Pagination + Sorting + Filtering
    PagedResponse<ProjectResponseDto> getProjectsWithFilter(ProjectFilterDto filterDto);

    ProjectResponseDto updateProject(Long id, ProjectRequestDto requestDto);

    void deleteProject(Long id);
}



//                 Client
//                   │
//                   ▼
//              TaskController
//                   │
//          calls interface methods
//                   ▼
//              TaskService
//                   │
//              implemented by
//                   ▼
//              TaskServiceImpl
//                   │
//                   ▼
//              TaskRepository
//                   │
//                   ▼
//              MySQL Database