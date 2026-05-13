package com.appointment.service;

import com.appointment.model.Department;
import java.util.List;


public interface DepartmentService {

    Department create(String name);

    void update(Department department);


    void delete(int departmentId);

    Department findById(int id);

    List<Department> findAll();
}
