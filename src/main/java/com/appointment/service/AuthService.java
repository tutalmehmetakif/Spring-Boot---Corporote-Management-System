package com.appointment.service;

import com.appointment.model.Employee;
import com.appointment.model.User;


public interface AuthService {


    User login(String email, String password);


    Employee getEmployeeForUser(int userId);

    User getCurrentUser();

    Employee getCurrentEmployee();

    void logout();

    boolean isLoggedIn();
    boolean isAdmin();
    boolean isEmployee();
}
