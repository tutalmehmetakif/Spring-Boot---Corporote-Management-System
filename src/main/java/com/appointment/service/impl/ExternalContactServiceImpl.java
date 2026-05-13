package com.appointment.service.impl;

import com.appointment.model.ExternalContact;
import com.appointment.repository.ExternalContactRepository;
import com.appointment.service.ExternalContactService;
import com.appointment.util.ValidationUtil;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class ExternalContactServiceImpl implements ExternalContactService {

    private final ExternalContactRepository repository;

    public ExternalContactServiceImpl(ExternalContactRepository repository) {
        this.repository = repository;
    }

    @Override
    public ExternalContact create(String fullName, String companyName,
                                  String title, String email, String phone) {
        ValidationUtil.requireNotBlank(fullName, "Full Name");
        if (email != null && !email.isBlank())
            ValidationUtil.requireValidEmail(email);

        ExternalContact ec = new ExternalContact();
        ec.setFullName(fullName.trim());
        ec.setCompanyName(companyName);
        ec.setTitle(title);
        ec.setEmail(email);
        ec.setPhone(phone);
        return repository.save(ec);
    }

    @Override
    public void update(ExternalContact contact) {
        ValidationUtil.requireNotBlank(contact.getFullName(), "Full Name");
        repository.save(contact);
    }

    @Override
    public void delete(int contactId) { repository.deleteById(contactId); }

    @Override
    public ExternalContact findById(int id) {
        return repository.findById(id)
                .orElseThrow(() -> new RuntimeException("External contact not found: #" + id));
    }

    @Override
    public List<ExternalContact> findAll() { return repository.findAll(); }

    @Override
    public List<ExternalContact> search(String kw) {
        return repository.searchByKeyword(kw);
    }
}