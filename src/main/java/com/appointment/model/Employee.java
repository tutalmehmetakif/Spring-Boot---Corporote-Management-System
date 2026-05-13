package com.appointment.model;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "employees")
public class Employee {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;

    @ManyToOne
    @JoinColumn(name = "department_id")
    private Department department;

    @ManyToOne
    @JoinColumn(name = "manager_employee_id")
    private Employee manager;

    private String title;
    private LocalDateTime createdAt;

    public Employee() {}

    public String getDisplayName() {
        return (user != null) ? user.getFullName() : "Employee#" + id;
    }

    public String getEmail() {
        return (user != null) ? user.getEmail() : null;
    }

    @Override
    public String toString() {
        return getDisplayName() + (title != null ? " – " + title : "");
    }
}