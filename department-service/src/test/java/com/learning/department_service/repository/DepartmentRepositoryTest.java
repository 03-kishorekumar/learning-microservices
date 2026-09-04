//  Repository Test (@DataJpaTest)
//  Tests only the JPA layer. Uses H2 in-memory DB.
//  No Spring MVC, no service layer.


package com.learning.department_service.repository;

import com.learning.department_service.Entity.Department;
import com.learning.department_service.Repository.DepartmentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.test.context.ActiveProfiles;
import java.util.Optional;
import static org.assertj.core.api.Assertions.assertThat;

// Loads ONLY JPA related beans
// Configures H2 in-memory database automatically
// Rolls back each test automatically (clean state)
// Does NOT load controllers or services
@DataJpaTest
@ActiveProfiles("test")
public class DepartmentRepositoryTest
{
    @Autowired
    private DepartmentRepository departmentRepository;

    // TestEntityManager — JPA helper for tests
    // Use to persist test data directly (bypass repository)
    // Ensures data is in DB before your repository test runs
    @Autowired
    private TestEntityManager entityManager;

    private Department department;

    // @BeforeEach — runs before every @Test method
    // Sets up fresh test data for each test
    @BeforeEach
    void setUp() {
        // Persist directly using TestEntityManager
        // entityManager.persistAndFlush() → saves + immediately flushes to H2
        department = entityManager.persistAndFlush(
                Department.builder()
                        .departmentCode("IT001")
                        .departmentName("Information Technology")
                        .location("Chennai")
                        .build()
        );
    }

    @Test
    @DisplayName("Should delete department")
    void delete_ExistingDepartment_DeletesSuccessfully() {
        departmentRepository.delete(department);

        Optional<Department> result =
                departmentRepository.findById(department.getId());

        assertThat(result).isEmpty();
    }

}
