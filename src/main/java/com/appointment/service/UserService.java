package com.appointment.service;

import com.appointment.model.User;
import com.appointment.model.enums.UserRole;
import java.util.List;

public interface UserService {

    User createUser(String fullName, String email, String phone,
                    String plainPassword, UserRole role);

    void updateUser(User user);

    void setActive(int userId, boolean active);

    void updateRole(int userId, UserRole role);

    void delete(int userId);

    User findById(int id);

    List<User> findAll();

    List<User> findByRole(UserRole role);
}