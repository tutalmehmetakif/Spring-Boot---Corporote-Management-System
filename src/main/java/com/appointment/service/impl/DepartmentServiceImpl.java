package com.appointment.service.impl;

import com.appointment.model.Department;
import com.appointment.repository.DepartmentRepository;
import com.appointment.repository.EmployeeRepository;
import com.appointment.service.DepartmentService;
import com.appointment.util.ValidationUtil;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class DepartmentServiceImpl implements DepartmentService {

    private final DepartmentRepository departmentRepository;
    private final EmployeeRepository   employeeRepository;

    public DepartmentServiceImpl(DepartmentRepository departmentRepository,
                                 EmployeeRepository employeeRepository) {
        this.departmentRepository = departmentRepository;
        this.employeeRepository   = employeeRepository;
    }

    @Override
    public Department create(String name) {
        ValidationUtil.requireNotBlank(name, "Department name");
        Department d = new Department();
        d.setName(name.trim());
        return departmentRepository.save(d);
    }

    @Override
    public void update(Department department) {
        ValidationUtil.requireNotBlank(department.getName(), "Department name");
        departmentRepository.save(department);
    }

    @Override
    public void delete(int departmentId) {
        long count = employeeRepository.countByDepartmentId(departmentId);
        if (count > 0)
            throw new IllegalStateException(
                    "There are " + count + " employees linked to this department.");
        departmentRepository.deleteById(departmentId);
    }

    @Override
    public Department findById(int id) {
        return departmentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Department not found: #" + id));
    }

    @Override
    public List<Department> findAll() { return departmentRepository.findAll(); }
}