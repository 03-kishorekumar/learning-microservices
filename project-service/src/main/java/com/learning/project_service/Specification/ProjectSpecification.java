// Specification represents database query condition.
// allows dynamically construct WHERE part of SQL query.

package com.learning.project_service.Specification;

// Specification pattern for dynamic filtering
// Converts TaskFilterDto into JPA Criteria API predicates

import com.learning.project_service.Entity.Project;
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

public class ProjectSpecification implements Specification<Project>
{

    // These represent filters received from client.
    private final String projectName;
    private final String status;

    // constructor receives filter values and stores them.
    public ProjectSpecification(String projectName, String status)
    {
        this.projectName = projectName;
        this.status = status;
    }

    // Spring Data JPA calls this method when it needs to build query.

    // @Override means This method comes from interface.
    // Compiler verifies that this method actually exists inside
    // If method name is wrong,compiler throws an error.
    @Override
    public Predicate toPredicate(Root<Project> root,    // Predicate represents condition. // root: represents Task entity/table.
                                 CriteriaQuery<?> query,    // query: overall query object
                                 CriteriaBuilder cb)    // criteriaBuilder: used to create conditions (like =, LIKE, etc.)
    {
        // Collect all conditions here
        List<Predicate> predicates = new ArrayList<>();

        // Add taskName filter only if client sent it
        // LIKE '%taskName%' — partial match, case insensitive
        if (StringUtils.hasText(projectName))
        {
            predicates.add(cb.like(
                    cb.lower(root.get("projectName")),
                    "%" + projectName.toLowerCase() + "%"));
        }

        // Add status filter only if client sent it
        // Exact match — status = 'PLANNING'
        if (StringUtils.hasText(status))
        {
            predicates.add(cb.equal(root.get("status"), status));
        }

        // Combine all conditions with AND
        return cb.and(predicates.toArray(new Predicate[0]));
    }

}
