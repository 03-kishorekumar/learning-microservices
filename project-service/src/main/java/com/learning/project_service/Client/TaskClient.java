package com.learning.project_service.Client;


import com.learning.project_service.Dto.TaskResponseDto;
import com.learning.project_service.fallBack.TaskClientFallback;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import java.util.List;


// @FeignClient — this interface is all need Spring generates actual HTTP client code
// name = service name in Eureka (resolves URL dynamically)
// fallback = class to use when task-service is down
@FeignClient(
        name = "task-service",
        fallback = TaskClientFallback.class
)

public interface TaskClient
{
    // This maps to GET http://task-service/api/tasks/project/{projectId}
    // Feign resolves "task-service" → actual URL via Eureka
    @GetMapping("/api/tasks/project/{projectId}")
    List<TaskResponseDto> getTasksByProjectId(@PathVariable Long projectId);

    @GetMapping("/api/tasks/{id}")
    TaskResponseDto getTaskById(@PathVariable Long id);

    @GetMapping("/api/tasks")
    List<TaskResponseDto> getAllTasks();

}
