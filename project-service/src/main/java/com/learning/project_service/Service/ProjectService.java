package com.learning.project_service.Service;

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

    List<ProjectResponseDto> getAllProjects();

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