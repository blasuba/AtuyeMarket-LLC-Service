package com.atuye_market.atuyemarket.controller;

import com.atuye_market.atuyemarket.dto.ContactDTO;
import com.atuye_market.atuyemarket.dto.ContactRequest;
import com.atuye_market.atuyemarket.model.Contact;
import com.atuye_market.atuyemarket.service.ContactService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/contacts")
@CrossOrigin(origins = "http://localhost:4200") // adjust origin for your Angular app
public class ContactController {

    private final ContactService service;

    public ContactController(ContactService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<ContactDTO> submitContact(@Valid @RequestBody ContactRequest request) {
        Contact saved = service.save(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(saved.getId())
                .toUri();
        return ResponseEntity.created(location).body(ContactDTO.fromEntity(saved));
    }


    @GetMapping
    public ResponseEntity<List<ContactDTO>> getAll() {
        List<ContactDTO> list = service.findAll().stream()
                .map(ContactDTO::fromEntity)
                .collect(Collectors.toList());
        return ResponseEntity.ok(list);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ContactDTO> getById(@PathVariable Long id) {
        return service.findById(id)
                .map(c -> ResponseEntity.ok(ContactDTO.fromEntity(c)))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }
    @DeleteMapping("/{id}")
    public ResponseEntity<Void>deleteById(@PathVariable Long id){
        service.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}