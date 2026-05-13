package com.appointment.service.impl;

import com.appointment.model.Employee;
import com.appointment.model.User;
import com.appointment.model.enums.UserRole;
import com.appointment.repository.DepartmentRepository;
import com.appointment.repository.EmployeeRepository;
import com.appointment.service.EmployeeService;
import com.appointment.service.UserService;
import com.appointment.util.ValidationUtil;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class EmployeeServiceImpl implements EmployeeService {

    private final EmployeeRepository   employeeRepository;
    private final DepartmentRepository departmentRepository;
    private final UserService          userService;

    public EmployeeServiceImpl(EmployeeRepository employeeRepository,
                               DepartmentRepository departmentRepository,
                               @Lazy UserService userService) {
        this.employeeRepository   = employeeRepository;
        this.departmentRepository = departmentRepository;
        this.userService          = userService;
    }

    @Override
    public Employee createEmployee(String fullName, String email, String phone,
                                   String plainPassword, Integer departmentId, String title) {
        ValidationUtil.requireNotBlank(fullName, "Full Name");
        ValidationUtil.requireValidEmail(email);
        ValidationUtil.requireNotBlank(plainPassword, "Password");

        User user = userService.createUser(fullName, email, phone, plainPassword, UserRole.EMPLOYEE);

        Employee emp = new Employee();
        emp.setUser(user);
        emp.setTitle(title);
        if (departmentId != null)
            departmentRepository.findById(departmentId)
                    .ifPresent(emp::setDepartment);

        return employeeRepository.save(emp);
    }

    @Override
    public void update(Employee employee) {
        employeeRepository.save(employee);
    }

    @Override
    public void delete(int employeeId) {
        employeeRepository.deleteById(employeeId);
    }

    @Override
    public Employee findById(int id) {
        return employeeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Employee not found: #" + id));
    }

    @Override
    public Employee findByUserId(int userId) {
        return employeeRepository.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException(
                        "Employee not found for User#" + userId));
    }

    @Override
    public List<Employee> findAll() { return employeeRepository.findAll(); }

    @Override
    public List<Employee> findByDepartment(int deptId) {
        return employeeRepository.findByDepartmentId(deptId);
    }

    @Override
    public List<Employee> search(String keyword) {
        return employeeRepository.searchByKeyword(keyword);
    }
}