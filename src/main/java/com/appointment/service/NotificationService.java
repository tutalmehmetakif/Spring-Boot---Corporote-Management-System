package com.appointment.service;

import com.appointment.model.Notification;
import java.util.List;

public interface NotificationService {

    void sendInvitation(int appointmentId, int recipientEmployeeId,
                        int participantId, String appointmentSubject,
                        String organizerName);

    void sendRsvpResponse(int appointmentId, int organizerEmployeeId,
                          String responderName, boolean accepted);

    List<Notification> getMyNotifications(int employeeId);

    int getUnreadCount(int employeeId);

    void markRead(int notificationId);

    void markAllRead(int employeeId);

    /** Update notification message — used after RSVP. */
    void updateMessage(int notificationId, String message);

    void delete(int notificationId);

    void deleteAll(int employeeId);
}