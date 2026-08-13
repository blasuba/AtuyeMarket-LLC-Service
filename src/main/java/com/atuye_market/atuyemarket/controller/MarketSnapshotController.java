package com.atuye_market.atuyemarket.controller;

import com.atuye_market.atuyemarket.dto.MarketSnapshotRequest;
import com.atuye_market.atuyemarket.model.Company;
import com.atuye_market.atuyemarket.model.MarketSnapshot;
import com.atuye_market.atuyemarket.service.CompanyService;
import com.atuye_market.atuyemarket.service.MarketSnapshotService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.net.URI;
import java.util.List;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/admin")
public class MarketSnapshotController {

    private final MarketSnapshotService snapshotService;
    private final CompanyService companyService;

    public MarketSnapshotController(MarketSnapshotService snapshotService, CompanyService companyService) {
        this.snapshotService = snapshotService;
        this.companyService = companyService;
    }

    @PostMapping("/companies/{companyId}/snapshots")
    public ResponseEntity<?> createSnapshot(@PathVariable Long companyId, @Valid @RequestBody MarketSnapshotRequest req) {
        Company company = companyService.findById(companyId).orElseThrow();
        MarketSnapshot s = req.toEntity(company);
        MarketSnapshot saved = snapshotService.create(s);
        URI location = URI.create(String.format("/admin/companies/%d/snapshots/%d", companyId, saved.getId()));
        return ResponseEntity.created(location).body(saved);
    }

    @GetMapping("/companies/{companyId}/snapshots")
    public ResponseEntity<List<MarketSnapshot>> listSnapshots(@PathVariable Long companyId) {
        Company company = companyService.findById(companyId).orElseThrow();
        return ResponseEntity.ok(snapshotService.findByCompany(company));
    }

    @GetMapping("/snapshots/stream")
    public SseEmitter stream(@RequestParam Long companyId) {
        return snapshotService.createEmitter(companyId);
    }
}

