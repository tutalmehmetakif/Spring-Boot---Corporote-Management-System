package com.appointment.service;

import com.appointment.model.ExternalContact;
import java.util.List;

public interface ExternalContactService {


    ExternalContact create(String fullName, String companyName,
                           String title, String email, String phone);

    void update(ExternalContact contact);

    void delete(int contactId);

    ExternalContact findById(int id);

    List<ExternalContact> findAll();

    /** Ad, şirket adı veya unvana göre arama. */
    List<ExternalContact> search(String keyword);
}