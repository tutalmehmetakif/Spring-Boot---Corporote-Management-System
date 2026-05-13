package com.appointment.service;

import com.appointment.model.Employee;
import java.util.List;


public interface EmployeeService {


    Employee createEmployee(String fullName, String email, String phone,
                             String plainPassword, Integer departmentId, String title);

    void update(Employee employee);

    void delete(int employeeId);

    Employee findById(int id);

    Employee findByUserId(int userId);

    List<Employee> findAll();

    List<Employee> findByDepartment(int departmentId);

    List<Employee> search(String keyword);
}
