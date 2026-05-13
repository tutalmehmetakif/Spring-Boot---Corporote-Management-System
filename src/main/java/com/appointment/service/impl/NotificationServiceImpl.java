package com.appointment.service.impl;

import com.appointment.model.Notification;
import com.appointment.model.enums.NotificationChannel;
import com.appointment.model.enums.NotificationStatus;
import com.appointment.model.enums.NotificationType;
import com.appointment.repository.NotificationRepository;
import com.appointment.service.NotificationService;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class NotificationServiceImpl implements NotificationService {

    private final NotificationRepository repository;

    public NotificationServiceImpl(NotificationRepository repository) {
        this.repository = repository;
    }

    @Override
    public void sendInvitation(int appointmentId, int recipientEmployeeId,
                               int participantId, String appointmentSubject,
                               String organizerName) {
        String message = organizerName + " invited you to \""
                + appointmentSubject + "\". Do you accept?";
        Notification n = new Notification();
        n.setRecipientEmployeeId(recipientEmployeeId);
        n.setChannel(NotificationChannel.IN_APP);
        n.setNotificationType(NotificationType.INVITATION);
        n.setMessage(message);
        n.setSendAt(LocalDateTime.now());
        n.setStatus(NotificationStatus.PENDING);
        n.setRead(false);
        n.setParticipantId(participantId);
        repository.save(n);
    }

    @Override
    public void sendRsvpResponse(int appointmentId, int organizerEmployeeId,
                                 String responderName, boolean accepted) {
        NotificationType type = accepted
                ? NotificationType.INVITATION_ACCEPTED
                : NotificationType.INVITATION_DECLINED;
        String message = responderName + (accepted
                ? " accepted your invitation."
                : " declined your invitation.");
        Notification n = new Notification();
        n.setRecipientEmployeeId(organizerEmployeeId);
        n.setChannel(NotificationChannel.IN_APP);
        n.setNotificationType(type);
        n.setMessage(message);
        n.setSendAt(LocalDateTime.now());
        n.setStatus(NotificationStatus.PENDING);
        n.setRead(false);
        repository.save(n);
    }

    @Override
    public List<Notification> getMyNotifications(int employeeId) {
        return repository.findByRecipientEmployeeId(employeeId);
    }

    @Override
    public int getUnreadCount(int employeeId) {
        return repository.countByRecipientEmployeeIdAndIsReadFalse(employeeId);
    }

    @Override
    public void markRead(int notificationId) {
        repository.findById(notificationId).ifPresent(n -> {
            n.setRead(true);
            repository.save(n);
        });
    }

    @Override
    public void markAllRead(int employeeId) {
        List<Notification> list = repository.findByRecipientEmployeeId(employeeId);
        list.forEach(n -> n.setRead(true));
        repository.saveAll(list);
    }

    @Override
    public void updateMessage(int notificationId, String message) {
        repository.findById(notificationId).ifPresent(n -> {
            n.setMessage(message);
            repository.save(n);
        });
    }

    @Override
    public void delete(int notificationId) { repository.deleteById(notificationId); }

    @Override
    public void deleteAll(int employeeId) {
        repository.deleteByRecipientEmployeeId(employeeId);
    }
}