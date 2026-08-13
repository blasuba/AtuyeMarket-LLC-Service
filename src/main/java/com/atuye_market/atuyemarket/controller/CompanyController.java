package com.atuye_market.atuyemarket.controller;

import com.atuye_market.atuyemarket.dto.CompanyRequest;
import com.atuye_market.atuyemarket.dto.CompanyDTO;
import com.atuye_market.atuyemarket.model.Company;
import com.atuye_market.atuyemarket.service.CompanyService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController // Changed from @Controller
@RequestMapping("/api/admin/companies")
@CrossOrigin(origins = "http://localhost:4200")
public class CompanyController {

    private final CompanyService service;

    public CompanyController(CompanyService service) {
        this.service = service;
    }

    // Angular will call this to fill the table
    @GetMapping
    public ResponseEntity<List<CompanyDTO>> list() {
        List<CompanyDTO> companies = service.findAll().stream()
                .map(CompanyDTO::fromEntity)
                .collect(Collectors.toList());
        return ResponseEntity.ok(companies);
    }

    // Angular sends a JSON object to create
    @PostMapping
    public ResponseEntity<CompanyDTO> create(@Valid @RequestBody CompanyRequest req) {
        Company saved = service.create(req.toEntity());
        return ResponseEntity.ok(CompanyDTO.fromEntity(saved));
    }

    // Angular sends a JSON object to update
    @PutMapping("/{id}")
    public ResponseEntity<CompanyDTO> update(@PathVariable Long id, @Valid @RequestBody CompanyRequest req) {
        // We use .map to convert the Optional<Company> into a ResponseEntity
        return service.update(id, req.toEntity())
                .map(updatedCompany -> ResponseEntity.ok(CompanyDTO.fromEntity(updatedCompany)))
                // If the ID wasn't found in the database, return a 404
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}