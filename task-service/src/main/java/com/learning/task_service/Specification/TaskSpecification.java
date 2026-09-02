// Specification represents database query condition.
// allows dynamically construct WHERE part of SQL query.

package com.learning.task_service.Specification;

// Specification pattern for dynamic filtering
// Converts TaskFilterDto into JPA Criteria API predicates

import com.learning.task_service.Entity.Task;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;
import java.util.ArrayList;
import java.util.List;

// Spring Data JPA provides: Specification<T>
// specification will be used to build conditions for Task entity.

public class TaskSpecification implements Specification<Task>
{
    // These represent filters received from client.
    private final String taskName;
    private final String status;
    private final Long projectId;

    // constructor receives filter values and stores them.
    public TaskSpecification(String taskName, String status, Long projectId) {
        this.taskName = taskName;
        this.status = status;
        this.projectId = projectId;
    }

    // Spring Data JPA calls this method when it needs to build query.

    // @Override means This method comes from interface.
    // Compiler verifies that this method actually exists inside
    // If method name is wrong,compiler throws an error.
    @Override
    public Predicate toPredicate(Root<Task> root, // Predicate represents condition. // root: represents Task entity/table.
                                 CriteriaQuery<?> query,    // query: overall query object
                                 CriteriaBuilder criteriaBuilder)   // criteriaBuilder: used to create conditions (like =, LIKE, etc.)
    {
        // Collect all conditions here
        List<Predicate> predicates = new ArrayList<>();

        // Add taskName filter only if client sent it
        // LIKE '%taskName%' — partial match, case insensitive
        if (StringUtils.hasText(taskName)) {
            predicates.add(criteriaBuilder.like(
                    criteriaBuilder.lower(root.get("taskName")),
                    "%" + taskName.toLowerCase() + "%"
            ));
        }

        // Add status filter only if client sent it
        // Exact match — status = 'TODO'
        if (StringUtils.hasText(status)) {
            predicates.add(criteriaBuilder.equal(
                    root.get("status"), status
            ));
        }

        // Add projectId filter only if client sent it
        if (projectId != null) {
            predicates.add(criteriaBuilder.equal(
                    root.get("projectId"), projectId
            ));
        }

        // Combine all conditions with AND
        return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
    }

}
