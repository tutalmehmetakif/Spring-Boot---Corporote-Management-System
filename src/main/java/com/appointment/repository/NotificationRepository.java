package com.appointment.repository;
import com.appointment.model.Notification;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface NotificationRepository extends JpaRepository<Notification, Integer> {
    List<Notification> findByRecipientEmployeeId(int employeeId);
    int countByRecipientEmployeeIdAndIsReadFalse(int employeeId);
    void deleteByRecipientEmployeeId(int employeeId);
}