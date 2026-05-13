package com.appointment.controller;

import com.appointment.model.Employee;
import com.appointment.model.User;
import com.appointment.service.AppointmentService;
import com.appointment.service.NotificationService;
import com.appointment.util.SessionManager;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import java.time.LocalDateTime;

@Controller
public class DashboardController {

    private final AppointmentService  appointmentService;
    private final NotificationService notificationService;

    public DashboardController(AppointmentService appointmentService,
                               NotificationService notificationService) {
        this.appointmentService  = appointmentService;
        this.notificationService = notificationService;
    }

    @GetMapping("/dashboard")
    public String dashboard(HttpSession session, Model model) {
        if (!SessionManager.isLoggedIn(session)) return "redirect:/login";

        User     user = SessionManager.getCurrentUser(session);
        Employee emp  = SessionManager.getCurrentEmployee(session);

        model.addAttribute("currentUser", user);
        model.addAttribute("currentEmployee", emp);

        if (emp != null) {
            model.addAttribute("myAppointments",
                    appointmentService.findByOrganizer(emp.getId()));
            model.addAttribute("unreadCount",
                    notificationService.getUnreadCount(emp.getId()));
        }

        model.addAttribute("allAppointments",
                appointmentService.findAll(null, null, null, null, null));
        return "dashboard";
    }
}