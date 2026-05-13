package com.appointment.model;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "external_contacts")
public class ExternalContact {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    private String fullName;
    private String companyName;
    private String title;
    private String email;
    private String phone;
    private LocalDateTime createdAt;

    public ExternalContact() {}

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder(fullName);
        if (title != null) sb.append(" (").append(title).append(")");
        if (companyName != null) sb.append(" — ").append(companyName);
        return sb.toString();
    }
}