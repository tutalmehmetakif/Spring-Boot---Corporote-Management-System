package com.appointment.service.impl;

import com.appointment.model.User;
import com.appointment.model.enums.UserRole;
import com.appointment.repository.UserRepository;
import com.appointment.service.UserService;
import com.appointment.util.PasswordUtil;
import com.appointment.util.ValidationUtil;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;

    public UserServiceImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public User createUser(String fullName, String email, String phone,
                           String plainPassword, UserRole role) {
        ValidationUtil.requireNotBlank(fullName, "Full Name");
        ValidationUtil.requireValidEmail(email);
        ValidationUtil.requireNotBlank(plainPassword, "Password");

        if (userRepository.findByEmail(email.trim()) != null)
            throw new IllegalArgumentException(
                    "This email address is already registered: " + email);

        String hash = PasswordUtil.hash(plainPassword);
        User user = new User();
        user.setFullName(fullName.trim());
        user.setEmail(email.trim());
        user.setPhone(phone);
        user.setPasswordHash(hash);
        user.setRole(role);
        user.setActive(true);
        return userRepository.save(user);
    }

    @Override
    public void updateUser(User user) {
        ValidationUtil.requireNotBlank(user.getFullName(), "Full Name");
        ValidationUtil.requireValidEmail(user.getEmail());
        userRepository.save(user);
    }

    @Override
    public void setActive(int userId, boolean active) {
        User user = findById(userId);
        user.setActive(active);
        userRepository.save(user);
    }

    @Override
    public void updateRole(int userId, UserRole role) {
        User user = findById(userId);
        user.setRole(role);
        userRepository.save(user);
    }

    @Override
    public void delete(int userId) {
        findById(userId);
        userRepository.deleteById(userId);
    }

    @Override
    public User findById(int id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found: #" + id));
    }

    @Override
    public List<User> findAll() { return userRepository.findAll(); }

    @Override
    public List<User> findByRole(UserRole role) {
        return userRepository.findByRole(role);
    }
}