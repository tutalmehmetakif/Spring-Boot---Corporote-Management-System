package com.appointment.service;

import com.appointment.model.Appointment;
import com.appointment.model.AppointmentParticipant;
import com.appointment.model.enums.AppointmentStatus;
import com.appointment.model.enums.ParticipantRole;
import com.appointment.model.enums.ResponseStatus;
import java.time.LocalDateTime;
import java.util.List;

public interface AppointmentService {

    // ── Oluşturma ─────────────────────────────────────────────────────────────

    Appointment create(int organizerEmployeeId, Integer roomId,
                       String subject, String description,
                       LocalDateTime startTime, LocalDateTime endTime);

    // ── Güncelleme ────────────────────────────────────────────────────────────

    Appointment update(int appointmentId, Integer roomId,
                       String subject, String description,
                       LocalDateTime startTime, LocalDateTime endTime);


    void updateStatus(int appointmentId, AppointmentStatus status);

    // ── İptal ─────────────────────────────────────────────────────────────────

    void cancel(int appointmentId, int requestingEmployeeId);

    // ── Silme (Admin only) ────────────────────────────────────────────────────


    void delete(int appointmentId);

    // ── Katılımcı Yönetimi ────────────────────────────────────────────────────

    AppointmentParticipant addEmployeeParticipant(int appointmentId,
                                                  int employeeId,
                                                  ParticipantRole role);

    AppointmentParticipant addExternalParticipant(int appointmentId,
                                                  int externalContactId,
                                                  ParticipantRole role);

    void removeParticipant(int participantId);

    void respondToInvitation(int participantId, ResponseStatus response);

    // ── Sorgular ──────────────────────────────────────────────────────────────

    Appointment findById(int id);

    List<Appointment> findAll(LocalDateTime from, LocalDateTime to,
                              Integer organizerEmployeeId,
                              Integer roomId,
                              AppointmentStatus status);

    List<Appointment> findByOrganizer(int organizerEmployeeId);

    List<Appointment> findByParticipant(int employeeId);

    List<Appointment> search(String keyword);
}