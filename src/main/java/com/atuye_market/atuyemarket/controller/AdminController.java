package com.atuye_market.atuyemarket.controller;

import com.atuye_market.atuyemarket.model.Company;
import com.atuye_market.atuyemarket.model.Product;
import com.atuye_market.atuyemarket.model.Contact;
import com.atuye_market.atuyemarket.model.MarketSnapshot;
import com.atuye_market.atuyemarket.repository.CompanyRepository;
import com.atuye_market.atuyemarket.repository.ProductRepository;
import com.atuye_market.atuyemarket.repository.ContactRepository;
import com.atuye_market.atuyemarket.repository.MarketSnapshotRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
//@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final CompanyRepository companyRepository;
    private final ProductRepository productRepository;
    private final ContactRepository contactRepository;
    private final MarketSnapshotRepository marketSnapshotRepository;

    public AdminController(CompanyRepository companyRepository,
                           ProductRepository productRepository,
                           ContactRepository contactRepository,
                           MarketSnapshotRepository marketSnapshotRepository) {
        this.companyRepository = companyRepository;
        this.productRepository = productRepository;
        this.contactRepository = contactRepository;
        this.marketSnapshotRepository = marketSnapshotRepository;
    }

    @PutMapping("/companies")
    public ResponseEntity<?> replaceCompanies(@RequestBody List<Company> all) {
        companyRepository.deleteAllInBatch();
        var saved = companyRepository.saveAll(all);
        return ResponseEntity.ok(saved);
    }

    // Products
    @GetMapping("/products")
    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    @PutMapping("/products")
    public ResponseEntity<?> replaceProducts(@RequestBody List<Product> all) {
        productRepository.deleteAllInBatch();
        var saved = productRepository.saveAll(all);
        return ResponseEntity.ok(saved);
    }

    // Contacts
    @GetMapping("/contacts")
    public List<Contact> getAllContacts() {
        return contactRepository.findAll();
    }

    @PutMapping("/contacts")
    public ResponseEntity<?> replaceContacts(@RequestBody List<Contact> all) {
        contactRepository.deleteAllInBatch();
        var saved = contactRepository.saveAll(all);
        return ResponseEntity.ok(saved);
    }

    // Market snapshots
    @GetMapping("/market-snapshots")
    public List<MarketSnapshot> getAllMarketSnapshots() {
        return marketSnapshotRepository.findAll();
    }

    @PutMapping("/market-snapshots")
    public ResponseEntity<?> replaceMarketSnapshots(@RequestBody List<MarketSnapshot> all) {
        marketSnapshotRepository.deleteAllInBatch();
        var saved = marketSnapshotRepository.saveAll(all);
        return ResponseEntity.ok(saved);
    }

}

