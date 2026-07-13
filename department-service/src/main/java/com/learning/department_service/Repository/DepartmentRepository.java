package com.learning.department_service.Repository;

import com.learning.department_service.Entity.Department;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface DepartmentRepository extends JpaRepository<Department, Long>
{

    // -----------------------------------------------
    // DERIVED QUERY METHODS
    // -----------------------------------------------

    Optional<Department> findByDepartmentCode(String departmentCode);

    Optional<Department> findByDepartmentName(String departmentName);

    List<Department> findByLocation(String location);

    List<Department> findByDepartmentNameContaining(String keyword);

    // SELECT COUNT(*) FROM departments WHERE location = ?
    Long countByLocation(String location);


    // -----------------------------------------------
    // JPQL QUERY
    // -----------------------------------------------

    // write own database query instead of depending on Spring Data's method-name conventions.
    @Query("SELECT d FROM Department d WHERE d.departmentCode = :code")  // This is JPQL (Java Persistence Query Language).It is NOT SQL.
    // SQL(Works with table names).  // JPQL Works with Entity classes. Department is NOT database table.It is Java Entity class.
    // JPQL always uses Entity class names and Java field names NOT table names and column names. Here d is an alias name.
    // :code - This is called Named Parameter. Spring replaces it during runtime.
    Optional<Department> findByCodeUsingJPQL(@Param("code") String code);   // @Param binds method parameter to named parameter (such as :code) used inside JPQL query.


    // -----------------------------------------------
    // NATIVE QUERY
    // -----------------------------------------------

    // write own database query instead of depending on Spring Data's method-name conventions.
    // value contains query that Hibernate will execute. // :location - This is called Named Parameter.
    // nativeQuery = true - Means This query is pure SQL.Hibernate does not treat it as JPQL.
    @Query(value = "SELECT * FROM departments WHERE location = :location", nativeQuery = true)
    List<Department> findByLocationNative(@Param("location") String location);


}
