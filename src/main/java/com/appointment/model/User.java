package com.appointment.model;

import com.appointment.model.enums.UserRole;
import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    private String fullName;
    private String email;
    private String phone;
    private String passwordHash;

    @Enumerated(EnumType.STRING)
    private UserRole role;

    @Column(name = "is_active")
    private boolean active;
    private LocalDateTime createdAt;

    public User() {}

    public boolean isAdmin()    { return UserRole.ADMIN == role; }
    public boolean isEmployee() { return UserRole.EMPLOYEE == role; }

    @Override
    public String toString() {
        return fullName + " <" + email + "> [" + role + "]";
    }
}