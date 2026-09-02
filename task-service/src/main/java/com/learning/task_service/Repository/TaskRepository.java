package com.learning.task_service.Repository;

import com.learning.task_service.Entity.Task;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import java.util.List;


public interface TaskRepository extends JpaRepository<Task, Long> , JpaSpecificationExecutor<Task>  // added this for Specification support
{
    // All tasks for a given project
    List<Task> findByProjectId(Long projectId);

    // Tasks by status
    List<Task> findByStatus(String status);

    // Tasks by project and status
    List<Task> findByProjectIdAndStatus(Long projectId, String status);

    // Count tasks per project
    Long countByProjectId(Long projectId);
}
