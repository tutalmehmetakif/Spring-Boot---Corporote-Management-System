package com.appointment.model;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "meeting_rooms")
public class MeetingRoom {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    private String name;
    private Integer floor;
    private int capacity;
    private String locationInfo;
    @Column(name = "is_active")
    private boolean active;
    private LocalDateTime createdAt;

    public MeetingRoom() {}

    @Override
    public String toString() {
        return name + (floor != null ? " (Kat " + floor + ")" : "")
                + " – " + capacity + " kişilik";
    }
}