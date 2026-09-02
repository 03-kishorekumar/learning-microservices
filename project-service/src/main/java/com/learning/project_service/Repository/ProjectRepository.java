package com.learning.project_service.Repository;

import com.learning.project_service.Entity.Project;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;
import java.util.List;


@Repository
public interface ProjectRepository extends JpaRepository<Project,Long>, JpaSpecificationExecutor<Project>   // added this for Specification support
{
    List<Project> findByStatus(String status);

    boolean existsByProjectName(String projectName);
}
