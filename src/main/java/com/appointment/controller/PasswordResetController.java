package com.appointment.controller;

import com.appointment.service.PasswordResetService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class PasswordResetController {

    private final PasswordResetService passwordResetService;

    public PasswordResetController(PasswordResetService passwordResetService) {
        this.passwordResetService = passwordResetService;
    }

    // Şifremi unuttum sayfası
    @GetMapping("/forgot-password")
    public String forgotPasswordPage() {
        return "forgot-password";
    }

    // Email gönder
    @PostMapping("/forgot-password")
    public String sendResetLink(@RequestParam String email,
                                RedirectAttributes ra) {
        try {
            passwordResetService.sendResetLink(email);
            ra.addFlashAttribute("success",
                    "Password reset link sent to " + email +
                            ". Please check your inbox.");
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/forgot-password";
    }

    // Şifre sıfırlama sayfası
    @GetMapping("/reset-password")
    public String resetPasswordPage(@RequestParam String token, Model model) {
        model.addAttribute("token", token);
        return "reset-password";
    }

    // Yeni şifreyi kaydet
    @PostMapping("/reset-password")
    public String resetPassword(@RequestParam String token,
                                @RequestParam String password,
                                @RequestParam String confirmPassword,
                                RedirectAttributes ra) {
        if (!password.equals(confirmPassword)) {
            ra.addFlashAttribute("error", "Passwords do not match.");
            ra.addFlashAttribute("token", token);
            return "redirect:/reset-password?token=" + token;
        }
        if (password.length() < 6) {
            ra.addFlashAttribute("error", "Password must be at least 6 characters.");
            ra.addFlashAttribute("token", token);
            return "redirect:/reset-password?token=" + token;
        }
        try {
            passwordResetService.resetPassword(token, password);
            ra.addFlashAttribute("success",
                    "Password reset successfully. You can now sign in.");
            return "redirect:/login";
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
            return "redirect:/reset-password?token=" + token;
        }
    }
}