package com.learning.task_service.Service;

import com.learning.task_service.Dto.TaskRequestDto;
import com.learning.task_service.Dto.TaskResponseDto;
import java.util.List;

public interface TaskService
{   // Its interface and specifies what methods must exist, but not how they are implemented.
    // There are no braces {}.Because interfaces only declare methods.

    TaskResponseDto createTask(TaskRequestDto requestDto);

    TaskResponseDto getTaskById(Long id);

    List<TaskResponseDto> getAllTasks();

    List<TaskResponseDto> getTasksByProjectId(Long projectId);

    TaskResponseDto updateTask(Long id, TaskRequestDto requestDto);

    void deleteTask(Long id);

}



//                 Client
//                   │
//                   ▼
//               TaskController
//                   │
//          calls interface methods
//                   ▼
//               TaskService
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
