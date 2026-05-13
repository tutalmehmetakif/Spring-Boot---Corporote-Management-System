package com.appointment.util;

import com.appointment.model.Employee;
import com.appointment.model.User;
import jakarta.servlet.http.HttpSession;

public class SessionManager {

    private SessionManager() {}

    public static void setCurrentUser(HttpSession session, User user) {
        session.setAttribute("currentUser", user);
    }

    public static void setCurrentEmployee(HttpSession session, Employee employee) {
        session.setAttribute("currentEmployee", employee);
    }

    public static User getCurrentUser(HttpSession session) {
        return (User) session.getAttribute("currentUser");
    }

    public static Employee getCurrentEmployee(HttpSession session) {
        return (Employee) session.getAttribute("currentEmployee");
    }

    public static boolean isLoggedIn(HttpSession session) {
        return getCurrentUser(session) != null;
    }

    public static boolean isAdmin(HttpSession session) {
        User user = getCurrentUser(session);
        return user != null && user.isAdmin();
    }

    public static void clear(HttpSession session) {
        session.invalidate();
    }
}