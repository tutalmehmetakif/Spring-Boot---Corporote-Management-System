package com.appointment.service.impl;

import com.appointment.model.Employee;
import com.appointment.model.User;
import com.appointment.repository.EmployeeRepository;
import com.appointment.repository.UserRepository;
import com.appointment.service.AuthService;
import com.appointment.util.PasswordUtil;
import org.springframework.stereotype.Service;

@Service
public class AuthServiceImpl implements AuthService {

    private final UserRepository     userRepository;
    private final EmployeeRepository employeeRepository;

    public AuthServiceImpl(UserRepository userRepository,
                           EmployeeRepository employeeRepository) {
        this.userRepository     = userRepository;
        this.employeeRepository = employeeRepository;
    }

    @Override
    public User login(String email, String password) {
        if (email == null || email.isBlank())
            throw new IllegalArgumentException("Email field cannot be empty.");
        if (password == null || password.isBlank())
            throw new IllegalArgumentException("Password field cannot be empty.");

        User user = userRepository.findByEmail(email.trim());
        if (user == null)
            throw new IllegalArgumentException("No user found with this email.");
        if (!user.isActive())
            throw new IllegalArgumentException("Your account has been deactivated.");
        if (!PasswordUtil.verify(password, user.getPasswordHash()))
            throw new IllegalArgumentException("Incorrect password.");

        return user;
    }

    @Override
    public Employee getEmployeeForUser(int userId) {
        return employeeRepository.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException(
                        "Employee record not found for User#" + userId));
    }

    // Web'de session HttpSession ile tutulur,
    // bu metodlar controller'da kullanılmaz artık
    @Override public User getCurrentUser()         { return null; }
    @Override public Employee getCurrentEmployee() { return null; }
    @Override public void logout()                 {}
    @Override public boolean isLoggedIn()          { return false; }
    @Override public boolean isAdmin()             { return false; }
    @Override public boolean isEmployee()          { return false; }
}