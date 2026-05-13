package com.appointment.repository;
import com.appointment.model.Appointment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface AppointmentRepository extends JpaRepository<Appointment, Integer> {
    List<Appointment> findByOrganizerId(int organizerEmployeeId);
    List<Appointment> findBySubjectContainingIgnoreCase(String keyword);
    @Query("SELECT a FROM Appointment a JOIN a.participants p WHERE p.employee.id = :empId")
    List<Appointment> findByParticipantEmployeeId(@Param("empId") int employeeId);
}