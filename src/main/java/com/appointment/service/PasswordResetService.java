package com.appointment.service;

public interface PasswordResetService {
    void sendResetLink(String email);
    boolean resetPassword(String token, String newPassword);
}