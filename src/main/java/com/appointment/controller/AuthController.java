package com.appointment.controller;

import com.appointment.model.Employee;
import com.appointment.model.User;
import com.appointment.service.AuthService;
import com.appointment.util.SessionManager;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @GetMapping("/")
    public String root() { return "redirect:/login"; }

    @GetMapping("/login")
    public String loginPage(HttpSession session) {
        if (SessionManager.isLoggedIn(session)) return "redirect:/dashboard";
        return "login";
    }

    @PostMapping("/login")
    public String doLogin(@RequestParam String email,
                          @RequestParam String password,
                          @RequestParam(required = false) String remember,
                          HttpSession session,
                          RedirectAttributes ra) {
        try {
            User user = authService.login(email, password);
            SessionManager.setCurrentUser(session, user);

            // Remember me — session 30 gün sürsün
            if ("on".equals(remember)) {
                session.setMaxInactiveInterval(60 * 60 * 24 * 30);
            } else {
                session.setMaxInactiveInterval(60 * 60 * 8); // 8 saat
            }

            try {
                Employee emp = authService.getEmployeeForUser(user.getId());
                SessionManager.setCurrentEmployee(session, emp);
            } catch (Exception ignored) {}

            return "redirect:/dashboard";
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
            return "redirect:/login";
        }
    }

    @GetMapping("/generate-hash")
    @ResponseBody
    public String generateHash(@RequestParam String password) {
        return com.appointment.util.PasswordUtil.hash(password);
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        SessionManager.clear(session);
        return "redirect:/login";
    }
}