package com.learning.project_service.Client;

import com.learning.project_service.Dto.TaskResponseDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import java.util.List;


@FeignClient(
        name = "task-service-resilience",       // different name to avoid bean conflict
        url = "${task.service.url:http://task-service}",
        contextId = "taskResilienceClient"      // unique context ID — required when two FeignClients point to same service
)
public interface TaskResilienceClient
{

    @GetMapping("/api/tasks/project/{projectId}")
    List<TaskResponseDto> getTasksByProjectId(@PathVariable Long projectId);

    @GetMapping("/api/tasks/{id}")
    TaskResponseDto getTaskById(@PathVariable Long id);

}
