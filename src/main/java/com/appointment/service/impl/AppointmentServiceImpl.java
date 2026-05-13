package com.appointment.service.impl;

import com.appointment.model.*;
import com.appointment.model.enums.*;
import com.appointment.repository.*;
import com.appointment.service.AppointmentService;
import com.appointment.service.NotificationService;
import com.appointment.util.ValidationUtil;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class AppointmentServiceImpl implements AppointmentService {

    private final AppointmentRepository            appointmentRepository;
    private final AppointmentParticipantRepository participantRepository;
    private final MeetingRoomRepository            meetingRoomRepository;
    private final EmployeeRepository               employeeRepository;
    private final ExternalContactRepository        externalContactRepository;
    private final NotificationRepository           notificationRepository;
    private final AuditLogRepository               auditLogRepository;
    private final NotificationService              notificationService;

    public AppointmentServiceImpl(
            AppointmentRepository appointmentRepository,
            AppointmentParticipantRepository participantRepository,
            MeetingRoomRepository meetingRoomRepository,
            EmployeeRepository employeeRepository,
            ExternalContactRepository externalContactRepository,
            NotificationRepository notificationRepository,
            AuditLogRepository auditLogRepository,
            NotificationService notificationService) {
        this.appointmentRepository     = appointmentRepository;
        this.participantRepository     = participantRepository;
        this.meetingRoomRepository     = meetingRoomRepository;
        this.employeeRepository        = employeeRepository;
        this.externalContactRepository = externalContactRepository;
        this.notificationRepository    = notificationRepository;
        this.auditLogRepository        = auditLogRepository;
        this.notificationService       = notificationService;
    }

    @Override
    public Appointment create(int organizerEmployeeId, Integer roomId,
                              String subject, String description,
                              LocalDateTime startTime, LocalDateTime endTime) {
        ValidationUtil.requireNotBlank(subject, "Subject");
        ValidationUtil.requireValidTimeRange(startTime, endTime);

        Employee organizer = employeeRepository.findById(organizerEmployeeId)
                .orElseThrow(() -> new RuntimeException("Employee not found: #" + organizerEmployeeId));

        Appointment appointment = new Appointment();
        appointment.setOrganizer(organizer);
        appointment.setSubject(subject);
        appointment.setDescription(description);
        appointment.setStartTime(startTime);
        appointment.setEndTime(endTime);
        appointment.setStatus(AppointmentStatus.DRAFT);

        if (roomId != null)
            meetingRoomRepository.findById(roomId)
                    .ifPresent(appointment::setRoom);

        return appointmentRepository.save(appointment);
    }

    @Override
    public Appointment update(int appointmentId, Integer roomId,
                              String subject, String description,
                              LocalDateTime startTime, LocalDateTime endTime) {
        ValidationUtil.requireNotBlank(subject, "Subject");
        ValidationUtil.requireValidTimeRange(startTime, endTime);

        Appointment existing = findById(appointmentId);
        if (!existing.isEditable())
            throw new IllegalStateException("Cancelled or completed appointments cannot be edited.");

        existing.setSubject(subject);
        existing.setDescription(description);
        existing.setStartTime(startTime);
        existing.setEndTime(endTime);

        if (roomId != null)
            meetingRoomRepository.findById(roomId).ifPresent(existing::setRoom);
        else
            existing.setRoom(null);

        return appointmentRepository.save(existing);
    }

    @Override
    public void updateStatus(int appointmentId, AppointmentStatus status) {
        Appointment appointment = findById(appointmentId);
        appointment.setStatus(status);
        appointmentRepository.save(appointment);
    }

    @Override
    public void cancel(int appointmentId, int requestingEmployeeId) {
        Appointment appointment = findById(appointmentId);
        if (!appointment.isCancellable())
            throw new IllegalStateException("This appointment cannot be cancelled.");
        appointment.setStatus(AppointmentStatus.CANCELLED);
        appointmentRepository.save(appointment);
    }

    @Override
    public void delete(int appointmentId) {
        findById(appointmentId);
        appointmentRepository.deleteById(appointmentId);
    }

    @Override
    public AppointmentParticipant addEmployeeParticipant(int appointmentId,
                                                         int employeeId,
                                                         ParticipantRole role) {
        Appointment appointment = findById(appointmentId);
        Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new RuntimeException("Employee not found: #" + employeeId));

        AppointmentParticipant p = new AppointmentParticipant();
        p.setAppointment(appointment);
        p.setEmployee(employee);
        p.setParticipantType(ParticipantType.EMPLOYEE);
        p.setParticipantRole(role);
        p.setResponseStatus(ResponseStatus.INVITED);
        participantRepository.save(p);

        notificationService.sendInvitation(
                appointmentId, employeeId, p.getId(),
                appointment.getSubject(),
                appointment.getOrganizer().getDisplayName());
        return p;
    }

    @Override
    public AppointmentParticipant addExternalParticipant(int appointmentId,
                                                         int externalContactId,
                                                         ParticipantRole role) {
        Appointment appointment = findById(appointmentId);
        ExternalContact ec = externalContactRepository.findById(externalContactId)
                .orElseThrow(() -> new RuntimeException("External contact not found: #" + externalContactId));

        AppointmentParticipant p = new AppointmentParticipant();
        p.setAppointment(appointment);
        p.setExternalContact(ec);
        p.setParticipantType(ParticipantType.EXTERNAL);
        p.setParticipantRole(role);
        p.setResponseStatus(ResponseStatus.INVITED);
        return participantRepository.save(p);
    }

    @Override
    public void removeParticipant(int participantId) {
        participantRepository.deleteById(participantId);
    }

    @Override
    public void respondToInvitation(int participantId, ResponseStatus response) {
        AppointmentParticipant p = participantRepository.findById(participantId)
                .orElseThrow(() -> new RuntimeException("Participant not found: #" + participantId));
        p.setResponseStatus(response);
        participantRepository.save(p);
    }

    @Override
    public Appointment findById(int id) {
        return appointmentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Appointment not found: #" + id));
    }

    @Override
    public List<Appointment> findAll(LocalDateTime from, LocalDateTime to,
                                     Integer organizerEmployeeId,
                                     Integer roomId,
                                     AppointmentStatus status) {
        return appointmentRepository.findAll();
    }

    @Override
    public List<Appointment> findByOrganizer(int organizerEmployeeId) {
        return appointmentRepository.findByOrganizerId(organizerEmployeeId);
    }

    @Override
    public List<Appointment> findByParticipant(int employeeId) {
        return appointmentRepository.findByParticipantEmployeeId(employeeId);
    }

    @Override
    public List<Appointment> search(String keyword) {
        ValidationUtil.requireNotBlank(keyword, "Search keyword");
        return appointmentRepository.findBySubjectContainingIgnoreCase(keyword.trim());
    }
}