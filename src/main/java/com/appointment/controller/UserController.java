package com.appointment.controller;

import com.appointment.model.User;
import com.appointment.model.enums.UserRole;
import com.appointment.service.UserService;
import com.appointment.util.SessionManager;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    public String list(HttpSession session, Model model) {
        if (!SessionManager.isLoggedIn(session)) return "redirect:/login";
        if (!SessionManager.isAdmin(session))    return "redirect:/dashboard";
        model.addAttribute("currentUser", SessionManager.getCurrentUser(session));
        model.addAttribute("currentEmployee", SessionManager.getCurrentEmployee(session));
        model.addAttribute("users", userService.findAll());
        model.addAttribute("roles", UserRole.values());
        return "users";
    }

    @PostMapping("/save")
    public String save(@RequestParam String fullName, @RequestParam String email,
                       @RequestParam(required = false) String phone,
                       @RequestParam String password, @RequestParam UserRole role,
                       HttpSession session, RedirectAttributes ra) {
        if (!SessionManager.isAdmin(session)) return "redirect:/dashboard";
        try {
            userService.createUser(fullName, email, phone, password, role);
            ra.addFlashAttribute("success", "User added.");
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/users";
    }

    @GetMapping("/toggle/{id}")
    public String toggle(@PathVariable int id, HttpSession session, RedirectAttributes ra) {
        if (!SessionManager.isAdmin(session)) return "redirect:/dashboard";
        try {
            User u = userService.findById(id);
            userService.setActive(id, !u.isActive());
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/users";
    }

    @PostMapping("/role/{id}")
    public String changeRole(@PathVariable int id, @RequestParam UserRole role,
                             HttpSession session, RedirectAttributes ra) {
        if (!SessionManager.isAdmin(session)) return "redirect:/dashboard";
        try {
            userService.updateRole(id, role);
            ra.addFlashAttribute("success", "Role updated.");
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/users";
    }

    @GetMapping("/delete/{id}")
    public String delete(@PathVariable int id, HttpSession session, RedirectAttributes ra) {
        if (!SessionManager.isAdmin(session)) return "redirect:/dashboard";
        try {
            User current = SessionManager.getCurrentUser(session);
            if (current.getId() == id) {
                ra.addFlashAttribute("error", "You cannot delete your own account.");
                return "redirect:/users";
            }
            userService.delete(id);
            ra.addFlashAttribute("success", "User deleted.");
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/users";
    }
}