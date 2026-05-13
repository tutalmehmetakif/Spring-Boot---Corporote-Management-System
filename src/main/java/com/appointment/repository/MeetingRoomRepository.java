package com.appointment.repository;
import com.appointment.model.MeetingRoom;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface MeetingRoomRepository extends JpaRepository<MeetingRoom, Integer> {
    List<MeetingRoom> findByActiveTrue();
    @Query("SELECT r FROM MeetingRoom r WHERE r.active = true AND r.id NOT IN " +
            "(SELECT a.room.id FROM Appointment a WHERE a.room IS NOT NULL AND a.id != :excludeId " +
            "AND a.startTime < :end AND a.endTime > :start)")
    List<MeetingRoom> findAvailableRooms(@Param("start") LocalDateTime start,
                                         @Param("end") LocalDateTime end,
                                         @Param("excludeId") int excludeId);
}