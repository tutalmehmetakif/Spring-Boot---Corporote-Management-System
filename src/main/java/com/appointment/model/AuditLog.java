package com.appointment.model;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "audit_logs")
public class AuditLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    private Integer userId;
    private String action;
    private String entityType;
    private Integer entityId;
    private String detail;
    private LocalDateTime loggedAt;

    public AuditLog() {}

    public AuditLog(Integer userId, String action,
                    String entityType, Integer entityId, String detail) {
        this.userId     = userId;
        this.action     = action;
        this.entityType = entityType;
        this.entityId   = entityId;
        this.detail     = detail;
    }
}