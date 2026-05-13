package com.appointment.service;

import com.appointment.model.MeetingRoom;
import java.time.LocalDateTime;
import java.util.List;

public interface MeetingRoomService {

    MeetingRoom create(String name, Integer floor, int capacity, String locationInfo);

    void update(MeetingRoom room);


    void delete(int roomId);


    void hardDelete(int roomId);

    MeetingRoom findById(int id);

    List<MeetingRoom> findAll();

    List<MeetingRoom> findActive();

    List<MeetingRoom> findAvailable(LocalDateTime start, LocalDateTime end,
                                    int excludeAppointmentId);
}