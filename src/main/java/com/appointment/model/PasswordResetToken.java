package com.appointment.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "password_reset_token")
public class PasswordResetToken {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    private String token;
    private String email;
    private LocalDateTime expiryDate;
    private boolean used;

    public PasswordResetToken() {}

    public PasswordResetToken(String token, String email) {
        this.token      = token;
        this.email      = email;
        this.expiryDate = LocalDateTime.now().plusMinutes(30);
        this.used       = false;
    }

    public boolean isExpired() {
        return LocalDateTime.now().isAfter(expiryDate);
    }

    public int getId()                            { return id; }
    public void setId(int id)                     { this.id = id; }
    public String getToken()                      { return token; }
    public void setToken(String token)            { this.token = token; }
    public String getEmail()                      { return email; }
    public void setEmail(String email)            { this.email = email; }
    public LocalDateTime getExpiryDate()          { return expiryDate; }
    public void setExpiryDate(LocalDateTime d)    { this.expiryDate = d; }
    public boolean isUsed()                       { return used; }
    public void setUsed(boolean used)             { this.used = used; }
}