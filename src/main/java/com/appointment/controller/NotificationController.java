package com.appointment.controller;

import com.appointment.service.NotificationService;
import com.appointment.util.SessionManager;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/notifications")
public class NotificationController {

    private final NotificationService notificationService;

    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @GetMapping
    public String list(HttpSession session, Model model) {
        if (!SessionManager.isLoggedIn(session)) return "redirect:/login";
        var emp = SessionManager.getCurrentEmployee(session);
        model.addAttribute("currentUser", SessionManager.getCurrentUser(session));
        model.addAttribute("currentEmployee", emp);
        if (emp != null) {
            model.addAttribute("notifications",
                    notificationService.getMyNotifications(emp.getId()));
            model.addAttribute("unreadCount",
                    notificationService.getUnreadCount(emp.getId()));
        }
        return "notifications";
    }

    @GetMapping("/read/{id}")
    public String markRead(@PathVariable int id, HttpSession session) {
        if (!SessionManager.isLoggedIn(session)) return "redirect:/login";
        notificationService.markRead(id);
        return "redirect:/notifications";
    }

    @GetMapping("/read-all")
    public String markAllRead(HttpSession session) {
        if (!SessionManager.isLoggedIn(session)) return "redirect:/login";
        var emp = SessionManager.getCurrentEmployee(session);
        if (emp != null) notificationService.markAllRead(emp.getId());
        return "redirect:/notifications";
    }

    @GetMapping("/delete/{id}")
    public String delete(@PathVariable int id, HttpSession session) {
        if (!SessionManager.isLoggedIn(session)) return "redirect:/login";
        notificationService.delete(id);
        return "redirect:/notifications";
    }

    @GetMapping("/delete-all")
    public String deleteAll(HttpSession session) {
        if (!SessionManager.isLoggedIn(session)) return "redirect:/login";
        var emp = SessionManager.getCurrentEmployee(session);
        if (emp != null) notificationService.deleteAll(emp.getId());
        return "redirect:/notifications";
    }
}