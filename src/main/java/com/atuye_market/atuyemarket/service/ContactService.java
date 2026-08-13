// java
package com.atuye_market.atuyemarket.service;

import com.atuye_market.atuyemarket.dto.ContactRequest;
import com.atuye_market.atuyemarket.model.Contact;
import com.atuye_market.atuyemarket.repository.ContactRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class ContactService {
    private final ContactRepository repo;

    public ContactService(ContactRepository repo) {
        this.repo = repo;
    }

    public Contact save(ContactRequest req) {
        Contact entity = req.toEntity();
        return repo.save(entity);
    }

    public List<Contact> findAll() {
        return repo.findAll();
    }

    public Optional<Contact> findById(Long id) {
        return repo.findById(id);
    }
    public void deleteById(Long id){
         repo.deleteById(id);
    }
}