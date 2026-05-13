package com.appointment.repository;
import com.appointment.model.Employee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface EmployeeRepository extends JpaRepository<Employee, Integer> {
    Optional<Employee> findByUserId(int userId);
    List<Employee> findByDepartmentId(int departmentId);
    long countByDepartmentId(int departmentId);
    @Query("SELECT e FROM Employee e WHERE e.user.fullName LIKE %:kw% OR e.user.email LIKE %:kw%")
    List<Employee> searchByKeyword(@Param("kw") String kw);
}