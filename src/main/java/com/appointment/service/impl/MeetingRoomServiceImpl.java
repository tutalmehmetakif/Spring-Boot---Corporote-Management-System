package com.appointment.service.impl;

import com.appointment.model.MeetingRoom;
import com.appointment.repository.MeetingRoomRepository;
import com.appointment.service.MeetingRoomService;
import com.appointment.util.ValidationUtil;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class MeetingRoomServiceImpl implements MeetingRoomService {

    private final MeetingRoomRepository repository;

    public MeetingRoomServiceImpl(MeetingRoomRepository repository) {
        this.repository = repository;
    }

    @Override
    public MeetingRoom create(String name, Integer floor, int capacity, String locationInfo) {
        ValidationUtil.requireNotBlank(name, "Room name");
        if (capacity < 1)
            throw new IllegalArgumentException("Capacity must be at least 1.");
        MeetingRoom room = new MeetingRoom();
        room.setName(name.trim());
        room.setFloor(floor);
        room.setCapacity(capacity);
        room.setLocationInfo(locationInfo);
        room.setActive(true);
        return repository.save(room);
    }

    @Override
    public void update(MeetingRoom room) {
        ValidationUtil.requireNotBlank(room.getName(), "Room name");
        if (room.getCapacity() < 1)
            throw new IllegalArgumentException("Capacity must be at least 1.");
        repository.save(room);
    }

    @Override
    public void delete(int roomId) {
        MeetingRoom room = findById(roomId);
        room.setActive(false); // soft delete
        repository.save(room);
    }

    @Override
    public void hardDelete(int roomId) {
        findById(roomId);
        repository.deleteById(roomId);
    }

    @Override
    public MeetingRoom findById(int id) {
        return repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Meeting room not found: #" + id));
    }

    @Override
    public List<MeetingRoom> findAll()    { return repository.findAll(); }

    @Override
    public List<MeetingRoom> findActive() { return repository.findByActiveTrue(); }

    @Override
    public List<MeetingRoom> findAvailable(LocalDateTime start, LocalDateTime end,
                                           int excludeAppointmentId) {
        ValidationUtil.requireValidTimeRange(start, end);
        return repository.findAvailableRooms(start, end, excludeAppointmentId);
    }
}