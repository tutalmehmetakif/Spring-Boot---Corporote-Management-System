package com.appointment.model;

import com.appointment.model.enums.ParticipantRole;
import com.appointment.model.enums.ParticipantType;
import com.appointment.model.enums.ResponseStatus;
import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "appointment_participants")
public class AppointmentParticipant {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @ManyToOne
    @JoinColumn(name = "appointment_id")
    private Appointment appointment;

    @Enumerated(EnumType.STRING)
    private ParticipantType participantType;

    @ManyToOne
    @JoinColumn(name = "employee_id")
    private Employee employee;

    @ManyToOne
    @JoinColumn(name = "external_contact_id")
    private ExternalContact externalContact;

    @Enumerated(EnumType.STRING)
    private ParticipantRole participantRole;

    @Enumerated(EnumType.STRING)
    private ResponseStatus responseStatus;

    public AppointmentParticipant() {}

    public String getDisplayName() {
        if (participantType == ParticipantType.EMPLOYEE && employee != null)
            return employee.getDisplayName();
        if (participantType == ParticipantType.EXTERNAL && externalContact != null)
            return externalContact.toString();
        return participantType.toString();
    }

    public String getDisplayEmail() {
        if (participantType == ParticipantType.EMPLOYEE && employee != null)
            return employee.getEmail();
        if (participantType == ParticipantType.EXTERNAL && externalContact != null)
            return externalContact.getEmail();
        return null;
    }
}