package com.appointment.repository;
import com.appointment.model.AppointmentParticipant;
import org.springframework.data.jpa.repository.JpaRepository;
public interface AppointmentParticipantRepository extends JpaRepository<AppointmentParticipant, Integer> {}