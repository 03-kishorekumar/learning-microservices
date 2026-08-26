package com.learning.project_service.fallBack;

import com.learning.project_service.Client.TaskClient;
import com.learning.project_service.Dto.TaskResponseDto;    // object that represents task information returned by task-service
import lombok.extern.slf4j.Slf4j;   // automatically creates logger inside class.
import org.springframework.stereotype.Component;
import java.util.List;


// Fallback — what to return when task-service is: Down completely,Timing out,Circuit breaker is OPEN
// Instead of crashing, return a default response
// This is called graceful degradation

@Component  // Create and manage an object of TaskClientFallback as Spring Bean.
@Slf4j      // Provides logging functionality
public class TaskClientFallback implements TaskClient
{
    @Override   // method is overriding method from TaskClient interface.
    public List<TaskResponseDto> getTasksByProjectId(Long projectId)    // This method is supposed to retrieve all tasks belonging to particular project.
    {
        log.warn("FALLBACK triggered: task-service is down for projectId: {}", projectId);
        // Return empty list instead of error
        // User gets project data without tasks
        // Better than a 500 error
        return List.of(TaskResponseDto.builder()    // creates an immutable list containing one element.
                .taskName("Task service is currently unavailable")
                .description("Please try again later")
                .status("UNAVAILABLE")
                .projectId(projectId)
                .build());
    }


    @Override
    public TaskResponseDto getTaskById(Long id)
    {
        log.warn("FALLBACK triggered: task-service is down for taskId: {}", id);

        return TaskResponseDto.builder()
                .taskName("Task service is currently unavailable")
                .status("UNAVAILABLE")
                .build();       // Creates final DTO.
    }


    @Override
    public List<TaskResponseDto> getAllTasks()
    {
        log.warn("FALLBACK triggered: task-service is down for getAllTasks");

        return List.of();       // returns an empty list.
    }

}


//                  project-service
//                        |
//                        |
//                  TaskClient
//                        |
//                        ▼
//                  task-service
//                        |
//                ┌───────┴────────┐
//                │                │
//              Available        Down/Error
//                │                │
//                ▼                ▼
//          Actual response   TaskClientFallback
//                                 |
//                     ┌───────────┼───────────┐
//                     │           │           │
//                     ▼           ▼           ▼
//                  By Project    By ID      All Tasks
//                     │           │           │
//                     ▼           ▼           ▼
//                  Fallback      Fallback   Empty List
