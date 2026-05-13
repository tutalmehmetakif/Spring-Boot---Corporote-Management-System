package com.appointment.model;

import com.appointment.model.enums.NotificationChannel;
import com.appointment.model.enums.NotificationStatus;
import com.appointment.model.enums.NotificationType;
import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "notifications")
public class Notification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @ManyToOne
    @JoinColumn(name = "appointment_id")
    private Appointment appointment;

    @Enumerated(EnumType.STRING)
    private NotificationChannel channel;

    private String recipientEmail;
    private String message;
    private LocalDateTime sendAt;

    @Enumerated(EnumType.STRING)
    private NotificationStatus status;

    private LocalDateTime createdAt;

    private Integer recipientEmployeeId;

    @Enumerated(EnumType.STRING)
    private NotificationType notificationType;

    private boolean isRead;
    private Integer participantId;

    public Notification() {}

    public boolean isInvitation() {
        return notificationType == NotificationType.INVITATION;
    }
}