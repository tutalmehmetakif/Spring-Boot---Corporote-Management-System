package com.appointment.model;

import com.appointment.model.enums.AppointmentStatus;
import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
@Entity
@Table(name = "appointments")
public class Appointment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @ManyToOne
    @JoinColumn(name = "organizer_employee_id")
    private Employee organizer;

    @ManyToOne
    @JoinColumn(name = "room_id")
    private MeetingRoom room;

    private String subject;
    private String description;
    private LocalDateTime startTime;
    private LocalDateTime endTime;

    @Enumerated(EnumType.STRING)
    private AppointmentStatus status;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    @OneToMany(mappedBy = "appointment", cascade = CascadeType.ALL)
    private List<AppointmentParticipant> participants = new ArrayList<>();

    public Appointment() {}

    public boolean isCancellable() {
        return status == AppointmentStatus.DRAFT
                || status == AppointmentStatus.CONFIRMED;
    }

    public boolean isEditable() {
        return status == AppointmentStatus.DRAFT
                || status == AppointmentStatus.CONFIRMED;
    }

    @Override
    public String toString() {
        return "[" + status + "] " + subject
                + " | " + startTime + " – " + endTime;
    }
}