package com.learning.employee_service.Repository;

import com.learning.employee_service.Entity.Employee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;


@Repository
public interface EmployeeRepository extends JpaRepository<Employee, Long>
{

    // -----------------------------------------------
    // DERIVED QUERY METHODS
    // -----------------------------------------------

    Optional<Employee> findByEmail(String email);

    List<Employee> findByDepartmentCode(String departmentCode);

    Optional<Employee> findByFirstNameAndLastName(String firstName, String lastName);

    List<Employee> findByJobTitle(String jobTitle);

    List<Employee> findByFirstNameContaining(String name);

    Long countByDepartmentCode(String departmentCode);

    // Check if email already exists — useful for duplicate validation
    boolean existsByEmail(String email);


    // -----------------------------------------------
    // JPQL QUERY
    // -----------------------------------------------

    // write own database query instead of depending on Spring Data's method-name conventions.
    @Query("SELECT e FROM Employee e WHERE e.departmentCode = :code AND e.jobTitle = :title")   // This is JPQL (Java Persistence Query Language).It is NOT SQL.
    // SQL(Works with table names).  // JPQL Works with Entity classes. Employee is NOT database table.It is Java Entity class.
    // JPQL always uses Entity class names and Java field names NOT table names and column names. Here e is alias name.
    // :code and :title - This is called Named Parameter. Spring replaces it during runtime.
    List<Employee> findByDepartmentAndTitle(    // @Param binds method parameter to named parameter (such as :code and :title) used inside JPQL query.
            @Param("code") String departmentCode,
            @Param("title") String jobTitle);


    // -----------------------------------------------
    // NATIVE QUERY
    // -----------------------------------------------

    // write own database query instead of depending on Spring Data's method-name conventions.
    // value contains query that Hibernate will execute. // :code - This is called Named Parameter.
    // nativeQuery = true - Means This query is pure SQL.Hibernate does not treat it as JPQL.
    @Query(value = "SELECT * FROM employees WHERE department_code = :code ORDER BY first_name ASC",
            nativeQuery = true)
    List<Employee> findByDepartmentCodeSortedNative(@Param("code") String code);


}
