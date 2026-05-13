package com.appointment.repository;
import com.appointment.model.ExternalContact;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ExternalContactRepository extends JpaRepository<ExternalContact, Integer> {
    @Query("SELECT e FROM ExternalContact e WHERE e.fullName LIKE %:kw% OR e.companyName LIKE %:kw%")
    List<ExternalContact> searchByKeyword(@Param("kw") String kw);
}