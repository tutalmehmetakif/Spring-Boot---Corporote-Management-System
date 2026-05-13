package com.appointment.service.impl;

import com.appointment.model.PasswordResetToken;
import com.appointment.model.User;
import com.appointment.repository.PasswordResetTokenRepository;
import com.appointment.repository.UserRepository;
import com.appointment.service.PasswordResetService;
import com.appointment.util.PasswordUtil;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import java.util.UUID;

@Service
public class PasswordResetServiceImpl implements PasswordResetService {

    private final UserRepository               userRepository;
    private final PasswordResetTokenRepository tokenRepository;
    private final JavaMailSender               mailSender;

    @Value("${app.base-url}")
    private String baseUrl;

    @Value("${spring.mail.username}")
    private String fromEmail;

    public PasswordResetServiceImpl(UserRepository userRepository,
                                    PasswordResetTokenRepository tokenRepository,
                                    JavaMailSender mailSender) {
        this.userRepository  = userRepository;
        this.tokenRepository = tokenRepository;
        this.mailSender      = mailSender;
    }

    @Override
    public void sendResetLink(String email) {
        // Email sistemde kayıtlı mı kontrol et
        User user = userRepository.findByEmail(email.trim());
        if (user == null)
            throw new IllegalArgumentException(
                    "No account found with this email address.");

        if (!user.isActive())
            throw new IllegalArgumentException(
                    "This account has been deactivated.");

        // Varsa eski token'ı sil
        tokenRepository.deleteByEmail(email.trim());

        // Yeni token oluştur
        String token = UUID.randomUUID().toString();
        PasswordResetToken resetToken =
                new PasswordResetToken(token, email.trim());
        tokenRepository.save(resetToken);

        // Email gönder
        String resetLink = baseUrl + "/reset-password?token=" + token;

        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(fromEmail);
        message.setTo(email.trim());
        message.setSubject("Password Reset — Appointment System");
        message.setText(
                "Hello " + user.getFullName() + ",\n\n" +
                        "You requested a password reset for your Appointment System account.\n\n" +
                        "Click the link below to reset your password:\n" +
                        resetLink + "\n\n" +
                        "This link will expire in 30 minutes.\n\n" +
                        "If you did not request this, please ignore this email.\n\n" +
                        "— Appointment System"
        );
        mailSender.send(message);
    }

    @Override
    public boolean resetPassword(String token, String newPassword) {
        PasswordResetToken resetToken = tokenRepository.findByToken(token);

        if (resetToken == null)
            throw new IllegalArgumentException("Invalid or expired reset link.");
        if (resetToken.isUsed())
            throw new IllegalArgumentException("This reset link has already been used.");
        if (resetToken.isExpired())
            throw new IllegalArgumentException("This reset link has expired. Please request a new one.");

        User user = userRepository.findByEmail(resetToken.getEmail());
        if (user == null)
            throw new IllegalArgumentException("User not found.");

        // Şifreyi güncelle
        user.setPasswordHash(PasswordUtil.hash(newPassword));
        userRepository.save(user);

        // Token'ı kullanıldı olarak işaretle
        resetToken.setUsed(true);
        tokenRepository.save(resetToken);

        return true;
    }
}